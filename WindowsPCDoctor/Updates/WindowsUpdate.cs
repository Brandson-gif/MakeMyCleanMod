namespace PCDoctor;

static class WindowsUpdate
{
    static dynamic Create(string id) => Activator.CreateInstance(Type.GetTypeFromProgID(id, true)!)!;

    public static Task<List<Finding>> Search() => Task.Run(() =>
    {
        var list = new List<Finding>();
        dynamic result = Create("Microsoft.Update.Session").CreateUpdateSearcher().Search("IsInstalled=0 and IsHidden=0");
        for (int i = 0; i < (int)result.Updates.Count; i++)
        {
            dynamic update = result.Updates.Item(i);
            string title = update.Title;
            string kind = (int)update.Type == 2 ? "Driver update from Windows Update" : "Windows update";
            list.Add(new(title, Level.Warning, kind, "Install through Windows Update. FIX also accepts this update's license terms.",
                true, () => Install((object)update)));
        }
        if (list.Count == 0) list.Add(new("Windows Update", Level.Ok, "No pending updates were offered.", "No action needed."));
        Log.Write("Windows Update: " + string.Join("; ", list.Select(f => f.Title)));
        return list;
    });

    static Task<(bool, string)> Install(object item) => Task.Run(() =>
    {
        dynamic update = item;
        if (!(bool)update.EulaAccepted) update.AcceptEula();
        dynamic updates = Create("Microsoft.Update.UpdateColl");
        updates.Add(update);
        dynamic session = Create("Microsoft.Update.Session");
        dynamic downloader = session.CreateUpdateDownloader();
        downloader.Updates = updates;
        downloader.Download();
        dynamic installer = session.CreateUpdateInstaller();
        installer.Updates = updates;
        dynamic result = installer.Install();
        int code = result.ResultCode;
        bool restart = result.RebootRequired;
        return (code == 2, $"Result code {code}" + (restart ? ". Restart required." : "."));
    });
}
