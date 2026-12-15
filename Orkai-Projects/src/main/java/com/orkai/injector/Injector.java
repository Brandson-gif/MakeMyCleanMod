package com.orkai.injector;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class Injector {
    // ── Win32 constants ──
    static final int PROCESS_ALL_ACCESS = 0x1FFFFF;
    static final uint MEM_COMMIT = 0x1000, MEM_RESERVE = 0x2000;
    static final uint PAGE_READWRITE = 0x04, PAGE_EXECUTE_READ = 0x20;
    static final uint LOAD_LIBRARY_AS_DATAFILE = 0x02;
    static final uint DONT_RESOLVE_DLL_REFERENCES = 0x01;
    static final int OPEN_EXISTING = 3, FILE_ATTRIBUTE_NORMAL = 128;
    static final uint INVALID_HANDLE = new uint(-1);

    // ── JNA types ──
    static class uint extends com.sun.jna.IntegerType {
        uint(int v) { super(32, v, true); }
        public int intValue() { return super.intValue(); }
    }

    interface Kernel32 extends StdCallLibrary {
        Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer CreateToolhelp32Snapshot(uint flags, uint th32ProcessID);
        int Process32First(Pointer hSnapshot, ProcessEntry32 lppe);
        int Process32Next(Pointer hSnapshot, ProcessEntry32 lppe);
        Pointer OpenProcess(uint desAccess, int inheritHandle, int pid);
        boolean CloseHandle(Pointer h);
        Pointer VirtualAllocEx(Pointer pAddr, Pointer lpAddress, uintptr dwSize, uint allocType, uint protect);
        boolean VirtualProtectEx(Pointer hProcess, Pointer lpAddress, uintptr dwSize, uint newProtect, int[] oldProtect);
        boolean VirtualFreeEx(Pointer hProcess, Pointer lpAddress, uintptr dwSize, uint freeType);
        boolean ReadProcessMemory(Pointer hProcess, Pointer lpBase, byte[] lpBuffer, uintptr size, int[] read);
        boolean WriteProcessMemory(Pointer hProcess, Pointer lpBase, byte[] buf, uintptr size, int[] written);
        Pointer CreateRemoteThread(Pointer hProcess, Pointer sec, uintptr stackSize, Pointer addr, Pointer arg, uint flags, int[] tid);
        int WaitForSingleObject(Pointer h, int ms);
        Pointer GetModuleHandleW(String name);
        Pointer GetProcAddress(Pointer mod, String name);
        IntPtr GetModuleFileNameW(Pointer hModule, char[] filename, uint size);
        uint GetFileAttributesW(String path);
        Pointer CreateFileW(String name, uint access, uint share, Pointer sec, uint disp, uint flags, Pointer template);
        uint GetFileType(Pointer hFile);
        IntPtr GetTickCount();
    }

    interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        IntPtr SetWindowsHookExW(int idHook, Pointer lpfn, Pointer hMod, uint dwThreadId);
        int CallNextHookEx(IntPtr hhk, int nCode, IntPtr wParam, IntPtr lParam);
    }

    static class ProcessEntry32 extends Structure {
        public uint dwSize, cntUsage, th32ProcessID, th32DefaultHeapID, th32ModuleID, cntThreads;
        public uint th32ParentProcessID;
        public int pcPriClassBase;
        public uint dwFlags;
        public char[] szExeFile = new char[260];
        public ProcessEntry32() { dwSize = Native.getNativeSize(ProcessEntry32.class).intValue(); }
        protected List<String> getFieldOrder() { return Arrays.asList("dwSize","cntUsage","th32ProcessID","th32DefaultHeapID","th32ModuleID","cntThreads","th32ParentProcessID","pcPriClassBase","dwFlags","szExeFile"); }
    }

    static class IntPtr extends com.sun.jna.IntegerType { IntPtr(int v){super(32,v,true);} public int intValue(){return super.intValue();} }
    static class uintptr extends com.sun.jna.IntegerType { uintptr(int v){super(32,v,true);} public int intValue(){return super.intValue();} }

    // ── Globals ──
    static Pointer hProcess, hKernel;
    static Kernel32 k32 = Kernel32.INSTANCE;
    static String clientJarPath, mcVersion, foundJar, mcDir;
    static List<String> args = new ArrayList<>(Continuing Injector.java from where it stopped)

```java
            args = new ArrayList<>();

    // ── Main ──
    public static void main(String[] args) throws Exception {
        new Injector().run();
    }

    void run() throws Exception {
        // Find Minecraft directory
        mcDir = findMcDir();
        if (mcDir == null) { die("Could not find .minecraft folder"); }

        // Find latest version
        mcVersion = findLatestVersion(mcDir);
        if (mcVersion == null) { die("No versions found in .minecraft"); }
        System.out.println("[Orkai] Detected MC version: " + mcVersion);

        // Find client jar
        clientJarPath = findClientJar(mcDir, mcVersion);
        if (clientJarPath == null) { die("Could not find client jar for " + mcVersion); }
        System.out.println("[Orkai] Client JAR: " + clientJarPath);

        // Build classpath from libraries
        String classpath = buildClasspath(mcDir, mcVersion);

        // Show launcher UI
        showLauncherUI();
    }

    // ── Auto-detect .minecraft directory ──
    String findMcDir() {
        String appData = System.getenv("APPDATA");
        String home = System.getProperty("user.home");
        String[] candidates = {
            appData + "/.minecraft",
            home + "/.minecraft",
            home + "/AppData/Roaming/.minecraft",
            // CurseForge
            home + "/CurseForge/.minecraft",
            // Prism
            home + "/PrismLauncher/.minecraft",
            home + "/.local/share/PrismLauncher/.minecraft",
            // Modrinth
            home + "/ModrinthApp/.minecraft",
            home + "/.local/share/ModrinthApp/.minecraft",
            // MultiMC
            home + "/MultiMC/.minecraft",
            home + "/multimc/.minecraft",
            // GDLauncher
            home + "/GDLauncher/.minecraft",
        };
        for (String c : candidates) {
            if (c != null && new File(c).exists()) return c;
        }
        // Also check next to the injector
        File local = new File(".minecraft");
        if (local.exists()) return local.getAbsolutePath();
        // Fallback
        return appData + "/.minecraft";
    }

    // ── Find latest version folder ──
    String findLatestVersion(String mcDir) {
        File versionsDir = new File(mcDir, "versions");
        if (!versionsDir.isDirectory()) return null;
        File[] dirs = versionsDir.listFiles(File::isDirectory);
        if (dirs == null || dirs.length == 0) return null;
        Arrays.sort(dirs, (a, b) -> b.getName().compareToIgnoreCase(a.getName()));
        return dirs[0].getName();
    }

    // ── Find client jar ──
    String findClientJar(String mcDir, String version) {
        File vDir = new File(mcDir, "versions/" + version);
        File jar = new File(vDir, version + ".jar");
        if (jar.exists()) return jar.getAbsolutePath();
        // Try snapshot or release pattern
        File[] jars = vDir.listFiles((d, n) -> n.endsWith(".jar"));
        if (jars != null && jars.length > 0) return jars[0].getAbsolutePath();
        return null;
    }

    // ── Build classpath from libraries ──
    String buildClasspath(String mcDir, String version) throws Exception {
        StringBuilder cp = new StringBuilder();
        cp.append(findClientJar(mcDir, version));
        // Read the version json for library list
        File vDir = new File(mcDir, "versions/" + version);
        File json = new File(vDir, version + ".json");
        if (json.exists()) {
            String content = new String(Files.readAllBytes(json.toPath()));
            // Simple parsing for library paths
            int idx = 0;
            while ((idx = content.indexOf("\"path\":", idx)) != -1) {
                int start = content.indexOf("\"", idx + 7);
                int end = content.indexOf("\"", start + 1);
                if (start > 0 && end > start) {
                    String libPath = start + 1 < end ? content.substring(start + 1, end) : "";
                    if (libPath.endsWith(".jar")) {
                        File lf = new File(mcDir, "libraries/" + libPath.replace('/', File.separatorChar));
                        if (lf.exists()) cp.append(";").append(lf.getAbsolutePath());
                    }
                }
                idx = end + 1;
            }
        }
        // Also add our client jar if separate
        File ourJar = new File("orkai-client.jar");
        if (ourJar.exists()) cp.append(";").append(ourJar.getAbsolutePath());
        return cp.toString();
    }

    // ── Launcher UI ──
    void showLauncherUI() {
        JFrame frame = new JFrame("Orkai Injector v1.0");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 340);
        frame.setResizable(false);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(18, 18, 24));

        // Title
        JLabel title = new JLabel("ORKAI", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(new Color(120, 80, 255));
        title.setBounds(0, 15, 500, 50);
        frame.add(title);

        JLabel sub = new JLabel("Injectable Client  •  " + mcVersion, SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(new Color(160, 160, 180));
        sub.setBounds(0, 60, 500, 25);
        frame.add(sub);

        // Path field
        JLabel pathLabel = new JLabel("Client JAR:");
        pathLabel.setForeground(new Color(160, 160, 180));
        pathLabel.setBounds(30, 100, 100, 20);
        frame.add(pathLabel);

        JTextField pathField = new JTextField(clientJarPath);
        pathField.setEditable(false);
        pathField.setBounds(130, 100, 330, 25);
        pathField.setBackground(new Color(30, 30, 40));
        pathField.setForeground(new Color(200, 200, 220));
        pathField.setFont(new Font("SansSerif", Font.PLAIN, 11));
        frame.add(pathField);

        // Browse button
        JButton browse = new JButton("Browse");
        browse.setBounds(130, 130, 80, 28);
        styleButton(browse);
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                pathField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });
        frame.add(browse);

        // Inject button
        JButton injectBtn = new JButton("▶  INJECT");
        injectBtn.setBounds(120, 180, 260, 50);
        injectBtn.setBackground(new Color(100, 60, 220));
        injectBtn.setForeground(Color.WHITE);
        injectBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
        injectBtn.setFocusPainted(false);
        injectBtn.setBorderPainted(false);
        injectBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        frame.add(injectBtn);

        // Status
        JLabel status = new JLabel("Ready to inject", SwingConstants.CENTER);
        status.setBounds(0, 250, 500, 25);
        status.setForeground(new Color(120, 200, 120));
        status.setFont(new Font("SansSerif", Font.PLAIN, 13));
        frame.add(status);

        JLabel footer = new JLabel("orkai.client  •  v1.0  •  " + mcVersion, SwingConstants.CENTER);
        footer.setBounds(0, 280, 500, 20);
        footer.setForeground(new Color(80, 80, 100));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        frame.add(footer);

        injectBtn.addActionListener(e -> {
            status.setText("Injecting...");
            status.setForeground(new Color(220, 180, 60));
            new Thread(() -> {
                try {
                    launchClient(pathField.getText(), status);
                    status.setText("✓ Injected successfully!");
                    status.setForeground(new Color(120, 200, 120));
                } catch (Exception ex) {
                    status.setText("Error: " + ex.getMessage());
                    status.setForeground(new Color(220, 80, 80));
                }
            }).start();
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    void styleButton(JButton b) {
        b.setBackground(new Color(40, 40, 55));
        b.setForeground(new Color(180, 180, 210));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
    }

    // ── Launch client ──
    void launchClient(String jarPath, JLabel status) throws Exception {
        String classpath = buildClasspath(mcDir, mcVersion);
        // Add the specified jar
        if (!classpath.contains(jarPath)) {
            classpath = jarPath + ";" + classpath;
        }
        // Find main class
        String mainClass = "com.orkai.OrkaiClient";

        ProcessBuilder pb = new ProcessBuilder();
        List<String> cmd = new ArrayList<>();
        cmd.add(System.getProperty("java.home") + "/bin/java");
        cmd.add("-Xmx4G");
        cmd.add("-Xms2G");
        cmd.add("-cp");
        cmd.add(classpath);
        cmd.add(mainClass);
        pb.command(cmd);
        pb.directory(new File(mcDir));
        pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        pb.start();
    }

    void die(String msg) {
        System.err.println("[Orkai] " + msg);
        try { Thread.sleep(3000); } catch (Exception ignored) {}
        System.exit(1);
    }
}
```