namespace PCDoctor;

enum Level { Ok, Warning, Error, Unknown }

record Finding(string Title, Level Level, string Detail, string Solution,
    bool Restart = false, Func<Task<(bool Ok, string Output)>>? Fix = null);
