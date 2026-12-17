using System.Text;

namespace PCDoctor;

static class Checks
{
    public static async Task<Finding> Sfc()
    {
        var r = await Runner.Run("sfc.exe", "/verifyonly", Encoding.Unicode);
        if (r.Output.Contains("did not find any integrity violations"))
            return new("System files", Level.Ok, "SFC found no integrity violations.", "No action needed.");
        if (r.Output.Contains("found integrity violations"))
            return new("System files", Level.Error, "SFC found corrupted protected files.", "Run sfc /scannow. If DISM also reports damage, fix that first.", true, Repair.Sfc);
        return new("System files", Level.Unknown, r.Output, "The result could not be read automatically (for example on non-English Windows). Read the text above.", true, Repair.Sfc);
    }

    public static async Task<Finding> Dism()
    {
        var r = await Runner.Run("dism.exe", "/English /Online /Cleanup-Image /ScanHealth");
        if (r.Output.Contains("No component store corruption detected"))
            return new("Component store", Level.Ok, "DISM found no corruption.", "No action needed.");
        if (r.Output.Contains("component store is repairable"))
            return new("Component store", Level.Error, "DISM found repairable corruption.", "Run DISM /RestoreHealth (may download files from Windows Update).", true, Repair.Dism);
        return new("Component store", Level.Unknown, r.Output, "Check the log for the DISM error.");
    }

    public static async Task<Finding> Disk()
    {
        var drive = Environment.SystemDirectory[..2];
        var r = await Runner.Run("chkdsk.exe", drive + " /scan");
        return r.Code == 0
            ? new($"File system ({drive})", Level.Ok, "CHKDSK online scan found no problems.", "No action needed.")
            : new($"File system ({drive})", Level.Warning, $"CHKDSK exit code {r.Code}.\r\n{r.Output}", "Schedule a disk check for the next restart.", true, Repair.Disk);
    }

    public static async Task<Finding> Hardware()
    {
        var r = await Runner.PowerShell(
            "Get-PhysicalDisk | % { \"Disk: $($_.FriendlyName) = $($_.HealthStatus)\" };" +
            "Get-CimInstance Win32_PnPEntity -Filter 'ConfigManagerErrorCode <> 0' | % { \"Device problem: $($_.Name) (code $($_.ConfigManagerErrorCode))\" }");
        if (r.Code != 0) return new("Hardware and devices", Level.Unknown, r.Output, "Windows did not return this information.");
        bool bad = r.Output.Contains("Device problem:") || r.Output.Contains("= Unhealthy") || r.Output.Contains("= Warning");
        return new("Hardware and devices", bad ? Level.Warning : Level.Ok, r.Output,
            bad ? "Check the listed items in Device Manager. Code 22 means disabled. Back up your data if a disk is not healthy."
                : "Windows reports no device errors or disk warnings. This is not a full hardware test.");
    }
}
