using System.Drawing.Drawing2D;

namespace PCDoctor;

static class Theme
{
    public static readonly Color Back = Color.FromArgb(22, 27, 34), Surface = Color.FromArgb(33, 40, 50),
        Text = Color.FromArgb(232, 237, 242), Muted = Color.FromArgb(154, 167, 180), Accent = Color.FromArgb(38, 132, 120);

    public static Color For(Level level) => level switch
    {
        Level.Ok => Color.FromArgb(87, 194, 128), Level.Warning => Color.FromArgb(232, 180, 80),
        Level.Error => Color.FromArgb(232, 105, 105), _ => Muted
    };

    public static Label Label(string text, float size = 10, Color? color = null, int width = 0) => new()
    {
        Text = text, AutoSize = true, ForeColor = color ?? Text, MaximumSize = new Size(width, 0),
        Font = new Font("Segoe UI Variable Text", size), Margin = new Padding(0, 0, 0, 6), UseMnemonic = false
    };

    public static Button Button(string text, Func<Task> click, Color? color = null)
    {
        var b = new RoundButton { Text = text, BackColor = color ?? Accent, ForeColor = Text };
        b.Click += async (_, _) =>
        {
            try { await click(); }
            catch (Exception ex) { Log.Write("ERROR " + ex); MessageBox.Show(ex.Message, "Windows PC Doctor"); }
        };
        return b;
    }
}

class RoundButton : Button
{
    public RoundButton()
    {
        FlatStyle = FlatStyle.Flat; FlatAppearance.BorderSize = 0; Size = new Size(150, 38);
        Font = new Font("Segoe UI Variable Text", 10); Cursor = Cursors.Hand;
    }

    protected override void OnResize(EventArgs e)
    {
        base.OnResize(e);
        using var path = new GraphicsPath();
        const int d = 12;
        path.AddArc(0, 0, d, d, 180, 90); path.AddArc(Width - d, 0, d, d, 270, 90);
        path.AddArc(Width - d, Height - d, d, d, 0, 90); path.AddArc(0, Height - d, d, d, 90, 90);
        path.CloseFigure();
        Region = new Region(path);
    }
}
