using System.Runtime.InteropServices;

namespace PCDoctor;

partial class MainForm
{
    [DllImport("user32.dll")] static extern bool ReleaseCapture();
    [DllImport("user32.dll")] static extern IntPtr SendMessage(IntPtr h, int msg, IntPtr w, IntPtr l);

    readonly FlowLayoutPanel cards = new() { Dock = DockStyle.Fill, AutoScroll = true, FlowDirection = FlowDirection.TopDown, WrapContents = false, Padding = new Padding(20) };
    readonly DataGridView grid = new() { Dock = DockStyle.Fill, ReadOnly = true, AllowUserToAddRows = false, RowHeadersVisible = false, Visible = false, BorderStyle = BorderStyle.None, BackgroundColor = Theme.Back, AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill, EnableHeadersVisualStyles = false };
    readonly TextBox history = new() { Dock = DockStyle.Fill, Multiline = true, ReadOnly = true, ScrollBars = ScrollBars.Vertical, Visible = false, BackColor = Theme.Back, ForeColor = Theme.Text, BorderStyle = BorderStyle.None, Font = new Font("Cascadia Mono", 9) };
    readonly Label status = new() { Dock = DockStyle.Bottom, Height = 30, ForeColor = Theme.Muted, Text = "Ready", Padding = new Padding(8, 6, 0, 0) };
    readonly ProgressBar progress = new() { Dock = DockStyle.Bottom, Height = 5, Style = ProgressBarStyle.Marquee, Visible = false };

    void InitializeComponent()
    {
        Text = "Windows PC Doctor";
        FormBorderStyle = FormBorderStyle.None;
        StartPosition = FormStartPosition.CenterScreen;
        ClientSize = new Size(1040, 700); MinimumSize = new Size(800, 560);
        BackColor = Theme.Back; ForeColor = Theme.Text; Padding = new Padding(6);
        Font = new Font("Segoe UI Variable Text", 10);

        var body = new Panel { Dock = DockStyle.Fill };
        body.Controls.AddRange([cards, grid, history, progress, status]);

        var title = new Panel { Dock = DockStyle.Top, Height = 40 };
        var name = new Label { Text = "Windows PC Doctor", Dock = DockStyle.Fill, TextAlign = ContentAlignment.MiddleLeft };
        name.MouseDown += (_, e) =>
        {
            if (e.Button != MouseButtons.Left) return;
            if (e.Clicks == 2) { ToggleMaximize(); return; }
            ReleaseCapture(); SendMessage(Handle, 0xA1, 2, 0);
        };
        title.Controls.Add(name);
        foreach (var (glyph, label, action) in new (string, string, Action)[] {
            ("—", "Minimize", () => WindowState = FormWindowState.Minimized),
            ("□", "Maximize or restore", ToggleMaximize),
            ("✕", "Close", Close) })
        {
            var b = new Button { Text = glyph, AccessibleName = label, Dock = DockStyle.Right, Width = 46, FlatStyle = FlatStyle.Flat, BackColor = Theme.Back, ForeColor = Theme.Text };
            b.FlatAppearance.BorderSize = 0;
            b.FlatAppearance.MouseOverBackColor = label == "Close" ? Color.FromArgb(196, 43, 28) : Theme.Surface;
            b.Click += (_, _) => action();
            title.Controls.Add(b);
        }

        var nav = new FlowLayoutPanel { Dock = DockStyle.Left, Width = 180, FlowDirection = FlowDirection.TopDown, Padding = new Padding(8, 16, 8, 0), BackColor = Theme.Surface };
        nav.Controls.Add(Theme.Button("Dashboard", () => { Show(cards); return Task.CompletedTask; }));
        nav.Controls.Add(Theme.Button("Drivers", ShowDrivers));
        nav.Controls.Add(Theme.Button("History and logs", () => { history.Text = Log.Read(); Show(history); return Task.CompletedTask; }));
        nav.Controls.Add(Theme.Button("Export report", Export));

        grid.DefaultCellStyle.BackColor = Theme.Back;
        grid.DefaultCellStyle.ForeColor = Theme.Text;
        grid.ColumnHeadersDefaultCellStyle.BackColor = Theme.Surface;
        grid.ColumnHeadersDefaultCellStyle.ForeColor = Theme.Text;

        Controls.AddRange([body, nav, title]);
    }

    void ToggleMaximize()
    {
        var screen = Screen.FromHandle(Handle);
        var area = screen.WorkingArea;
        MaximizedBounds = new Rectangle(area.X - screen.Bounds.X, area.Y - screen.Bounds.Y, area.Width, area.Height);
        WindowState = WindowState == FormWindowState.Maximized ? FormWindowState.Normal : FormWindowState.Maximized;
    }

    // Resize borders for the borderless window.
    protected override void WndProc(ref Message m)
    {
        base.WndProc(ref m);
        if (m.Msg != 0x84 || WindowState != FormWindowState.Normal) return;
        long l = m.LParam.ToInt64();
        var p = PointToClient(new Point((short)l, (short)(l >> 16)));
        const int g = 8;
        bool left = p.X < g, right = p.X >= ClientSize.Width - g, top = p.Y < g, bottom = p.Y >= ClientSize.Height - g;
        int hit = top && left ? 13 : top && right ? 14 : bottom && left ? 16 : bottom && right ? 17
            : left ? 10 : right ? 11 : top ? 12 : bottom ? 15 : 0;
        if (hit != 0) m.Result = hit;
    }
}
