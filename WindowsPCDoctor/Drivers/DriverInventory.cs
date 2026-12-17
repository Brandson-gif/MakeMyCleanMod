using System.Data;
using System.Text.Json;

namespace PCDoctor;

static class DriverInventory
{
    public static async Task<DataTable> Load()
    {
        var r = await Runner.PowerShell(
            "$e=@{};Get-CimInstance Win32_PnPEntity | % { $e[$_.DeviceID]=$_.ConfigManagerErrorCode };" +
            "@(Get-CimInstance Win32_PnPSignedDriver | ? DeviceName | sort DeviceName | % { [pscustomobject]@{" +
            "Device=$_.DeviceName;Manufacturer=$_.Manufacturer;'Hardware ID'=$_.HardWareID;Version=$_.DriverVersion;" +
            "Date=$(if($_.DriverDate){$_.DriverDate.ToString('yyyy-MM-dd')});Signed=\"$($_.IsSigned)\";" +
            "Status=$(if($e[$_.DeviceID]){\"Error $($e[$_.DeviceID])\"}else{'OK'}) } }) | ConvertTo-Json -Compress");
        if (r.Code != 0) throw new InvalidOperationException(r.Output);
        var table = new DataTable();
        using var json = JsonDocument.Parse(r.Output);
        foreach (var item in json.RootElement.EnumerateArray())
        {
            foreach (var p in item.EnumerateObject())
                if (!table.Columns.Contains(p.Name)) table.Columns.Add(p.Name);
            var row = table.NewRow();
            foreach (var p in item.EnumerateObject()) row[p.Name] = p.Value.ToString();
            table.Rows.Add(row);
        }
        return table;
    }
}
