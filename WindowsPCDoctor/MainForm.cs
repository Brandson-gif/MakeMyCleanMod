using System.Diagnostics;
using System.Runtime.InteropServices;

namespace PCDoctor;

partial class MainForm : Form
{
    bool busy;

    public MainForm()
    {
        InitializeComponent();
        ShowOverview();
        cards.Resize += (_, _) => { foreach (Control c in cards.Controls) if (c is FlowLayoutPanel) c.MinimumSize = new Size(CardWidth, 0); };
        FormClosing += (_, e) =>
        {
            if (busy && MessageBox.Show("A scan or repair is still running. Closing now does not stop it safely. Close anyway?",
                "Windows PC Doctor", MessageBoxButtons.YesNo, MessageBoxIcon.Warning) != DialogResult.Yes) e.Cancel = true;
        };
    }

    int CardWidth => Math.Max(400, cards.ClientSize.Width - 70);

    void Show(Control view) { foreach (var c in new Control[] { cards, grid, history }) c.Visible = c == view; }

    void SetBusy(bool value, string text) { busy = value; progress.Visible = value; status.Text = text; }

    FlowLayoutPanel Card(params Control[] content)
    {
        var card = new FlowLayoutPanel { FlowDirection = FlowDirection.TopDown, WrapContents = false, AutoSize = true, BackColor = Theme.Surface, Padding = new Padding(16), Margin = new Padding(0, 0, 0, 12), MinimumSize = new Size(CardWidth, 0) };
        card.Controls.AddRange(content);
        cards.Controls.Add(card);
        return card;
    }

    void ShowOverview()
    {
        cards.Controls.Clear();
        var d = new DriveInfo(Path.GetPathRoot(Environment.SystemDirectory)!);
        var last = Path.Combine(Log.Folder, "lastscan.txt");
        Card(Theme.Label("PC Health Center", 20),
            Theme.Label($"{Environment.MachineName}, {RuntimeInformation.OSDescription}"),
            Theme.Label($"Processor: {Environment.GetEnvironmentVariable("PROCESSOR_IDENTIFIER")}"),
            Theme.Label($"Memory: {GC.GetGCMemoryInfo().TotalAvailableMemoryBytes / 1073741824.0:F1} GB usable"),
            Theme.Label($"{d.Name} {d.AvailableFreeSpace / 1073741824} GB free of {d.TotalSize / 1073741824} GB"),
            Theme.Label("Last scan: " + (File.Exists(last) ? File.ReadAllText(last) : "never"), color: Theme.Muted),
            Theme.Button("Start Full PC Scan", Scan));
    }

    async Task Scan()
    {
        if (busy) return;
        if (!Runner.IsAdmin)
        {
            if (MessageBox.Show("SFC, DISM and CHKDSK need administrator rights. Restart as administrator now?",
                "Administrator rights", MessageBoxButtons.YesNo) == DialogResult.Yes)
            {
                Process.Start(new ProcessStartInfo(Environment.ProcessPath!) { UseShellExecute = true, Verb = "runas" });
                Close();
            }
            return;
        }
        ShowOverview();
        var steps = new (string Name, Func<Task<List<Finding>>> Run)[] {
            ("component store (DISM)", async () => [await Checks.Dism()]),
            ("system files (SFC)", async () => [await Checks.Sfc()]),
            ("disk (CHKDSK)", async () => [await Checks.Disk()]),
            ("hardware and devices", async () => [await Checks.Hardware()]),
            ("Windows Update and drivers", WindowsUpdate.Search) };
        Log.Write("Full scan started");
        for (int i = 0; i < steps.Length; i++)
        {
            SetBusy(true, $"Step {i + 1} of {steps.Length}: checking {steps[i].Name}. This can take several minutes.");
            try { foreach (var f in await steps[i].Run()) AddFinding(f); }
            catch (Exception ex) { AddFinding(new(steps[i].Name, Level.Unknown, ex.Message, "This check failed. See History and logs.")); Log.Write("ERROR " + ex); }
        }
        Directory.CreateDirectory(Log.Folder);
        File.WriteAllText(Path.Combine(Log.Folder, "lastscan.txt"), DateTime.Now.ToString("g"));
        SetBusy(false, "Scan finished. Review each result and choose FIX or SKIP.");
    }

    void AddFinding(Finding f)
    {
        Log.Write($"RESULT {f.Title}: {f.Level}. {f.Detail}");
        int w = CardWidth - 50;
        var detail = f.Detail.Length > 700 ? f.Detail[..700] + "… (full text in History and logs)" : f.Detail;
        var card = Card(Theme.Label($"{f.Level}: {f.Title}", 13, Theme.For(f.Level), w), Theme.Label(detail, width: w),
            Theme.Label(f.Solution + (f.Fix != null && f.Restart ? " A restart may be required." : ""), color: Theme.Muted, width: w));
        if (f.Fix == null) return;
        var row = new FlowLayoutPanel { AutoSize = true };
        row.Controls.Add(Theme.Button("FIX", () => ApplyFix(f, row)));
        row.Controls.Add(Theme.Button("SKIP", () =>
        {
            Log.Write("SKIPPED " + f.Title);
            row.Controls.Clear(); row.Controls.Add(Theme.Label("Skipped", color: Theme.Muted));
            return Task.CompletedTask;
        }, Theme.Back));
        card.Controls.Add(row);
    }

    async Task ApplyFix(Finding f, FlowLayoutPanel row)
    {
        if (busy) { MessageBox.Show("Wait until the current task is finished."); return; }
        if (MessageBox.Show($"{f.Title}\n\n{f.Solution}\n\nDo you want to run this repair?", "Approve repair",
            MessageBoxButtons.YesNo, MessageBoxIcon.Question) != DialogResult.Yes) return;
        SetBusy(true, "Creating a restore point…");
        try
        {
            var point = await Repair.RestorePoint();
            if (!point.Ok && MessageBox.Show("No new restore point was created (System Protection may be off, or one was made in the last 24 hours).\n\n"
                + point.Output + "\n\nContinue anyway?", "Restore point", MessageBoxButtons.YesNo) != DialogResult.Yes) return;
            status.Text = "Repairing: " + f.Title + ". Do not turn off the PC.";
            var result = await f.Fix!();
            var text = result.Ok ? "Command completed. Scan again to verify." : "Repair failed. See History and logs.";
            Log.Write($"REPAIR {f.Title}: {(result.Ok ? "SUCCESS" : "FAILED")} {result.Output}");
            row.Controls.Clear();
            row.Controls.Add(Theme.Label(text, color: Theme.For(result.Ok ? Level.Ok : Level.Error)));
            MessageBox.Show(text + "\n\n" + result.Output, f.Title);
        }
        finally { SetBusy(false, "Ready"); }
    }

    async Task ShowDrivers()
    {
        Show(grid);
        if (busy) return;
        SetBusy(true, "Reading installed drivers…");
        try
        {
            var table = await DriverInventory.Load();
            grid.DataSource = table;
            SetBusy(false, $"{table.Rows.Count} drivers. Verified updates appear in the Full PC Scan via Windows Update.");
        }
        finally { if (busy) SetBusy(false, "Driver list could not be loaded."); }
    }

    Task Export()
    {
        using var dialog = new SaveFileDialog { Filter = "Text report|*.txt", FileName = $"PCDoctor-{DateTime.Now:yyyyMMdd}.txt" };
        if (dialog.ShowDialog(this) == DialogResult.OK) File.WriteAllText(dialog.FileName, Log.Read());
        return Task.CompletedTask;
    }
}
