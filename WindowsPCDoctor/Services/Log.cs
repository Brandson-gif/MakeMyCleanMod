namespace PCDoctor;

static class Log
{
    public static readonly string Folder = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "WindowsPCDoctor");
    public static string File_ => Path.Combine(Folder, "history.log");
    static readonly object Gate = new();

    public static void Write(string text)
    {
        try { lock (Gate) { Directory.CreateDirectory(Folder); File.AppendAllText(File_, $"[{DateTime.Now:yyyy-MM-dd HH:mm:ss}] {text}{Environment.NewLine}"); } }
        catch (IOException) { }
    }

    public static string Read() => File.Exists(File_) ? File.ReadAllText(File_) : "No history yet.";
}
