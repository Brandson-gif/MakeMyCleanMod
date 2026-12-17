namespace PCDoctor;

static class Program
{
    [STAThread]
    static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.SetColorMode(SystemColorMode.Dark);
        Application.ThreadException += (_, e) => { Log.Write("ERROR " + e.Exception); MessageBox.Show(e.Exception.Message, "Windows PC Doctor"); };
        Application.Run(new MainForm());
    }
}
