using System.Diagnostics;
using System.Security.Principal;
using System.Text;

namespace PCDoctor;

static class Runner
{
    public static bool IsAdmin => new WindowsPrincipal(WindowsIdentity.GetCurrent()).IsInRole(WindowsBuiltInRole.Administrator);

    public static async Task<(int Code, string Output)> Run(string exe, string args, Encoding? encoding = null)
    {
        var info = new ProcessStartInfo(Path.Combine(Environment.SystemDirectory, exe), args)
        {
            UseShellExecute = false, CreateNoWindow = true,
            RedirectStandardOutput = true, RedirectStandardError = true,
            StandardOutputEncoding = encoding
        };
        using var process = Process.Start(info) ?? throw new InvalidOperationException("Could not start " + exe);
        var output = process.StandardOutput.ReadToEndAsync();
        var error = process.StandardError.ReadToEndAsync();
        await process.WaitForExitAsync();
        var text = (await output + await error).Replace("\0", "").Trim();
        Log.Write($"{exe} {(args.Length > 200 ? "(script)" : args)} -> exit {process.ExitCode}\r\n{(text.Length > 5000 ? text[..5000] : text)}");
        return (process.ExitCode, text);
    }

    public static Task<(int Code, string Output)> PowerShell(string script)
    {
        script = "$ProgressPreference='SilentlyContinue';$ErrorActionPreference='Stop';[Console]::OutputEncoding=[Text.Encoding]::UTF8;" + script;
        var encoded = Convert.ToBase64String(Encoding.Unicode.GetBytes(script));
        return Run(@"WindowsPowerShell\v1.0\powershell.exe", "-NoProfile -NonInteractive -EncodedCommand " + encoded, Encoding.UTF8);
    }
}
