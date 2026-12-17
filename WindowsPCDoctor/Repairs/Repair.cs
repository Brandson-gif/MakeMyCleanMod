using System.Text;

namespace PCDoctor;

static class Repair
{
    static async Task<(bool Ok, string Output)> Result(Task<(int Code, string Output)> task)
    {
        var r = await task;
        return (r.Code == 0, r.Output);
    }
    public static Task<(bool Ok, string Output)> Sfc() => Result(Runner.Run("sfc.exe", "/scannow", Encoding.Unicode));
    public static Task<(bool Ok, string Output)> Dism() => Result(Runner.Run("dism.exe", "/English /Online /Cleanup-Image /RestoreHealth"));
    // Marks the volume dirty so Windows runs chkdsk at the next start (works in every display language).
    public static Task<(bool Ok, string Output)> Disk() => Result(Runner.Run("fsutil.exe", "dirty set " + Environment.SystemDirectory[..2]));
    public static Task<(bool Ok, string Output)> RestorePoint() => Result(Runner.PowerShell(
        "Checkpoint-Computer -Description 'Windows PC Doctor' -RestorePointType MODIFY_SETTINGS -WarningAction Stop"));
}
