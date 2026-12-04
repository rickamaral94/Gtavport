package com.gtavrecomp.app;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Gtavport: o jogo está pronto para este APK? A instalação e a compilação no aparelho são as do upstream
 * (SetupActivity + BuildService, assets/kit.zip, ferramentas lib*_exe.so); esta classe só decide quando uma
 * files/libgtav_game.so já compilada continua valendo.
 *
 * O upstream exige o mesmo hash da libgtav_fast.so (linha "shell" do files/game.txt): toda versão nova do app
 * pediria outra compilação (dezenas de minutos no aparelho). Aqui vale também a mesma chave de interface (linha
 * "abi", odin2/abi/game_abi.sh): o kit (manifest, partição, headers) e os nomes que o jogo importa da
 * libgtav_fast.so e da librexruntime.so. Com a chave igual, o game.txt passa a apontar para esta libgtav_fast.so
 * e a tela de setup do upstream também a aceita.
 */
public final class Odin2Game {
    static final String TAG = "Odin2Game";
    static final String ABI_ASSET = "gtavport-game-abi.txt";
    static final String DATA_MARKER = "gtav-recomp data 1";  // loader::IsDataInstalled
    private static volatile Boolean readyCache;

    private Odin2Game() {}

    /** Dados instalados (data/data_installed.txt do upstream) e biblioteca do jogo compatível. */
    static boolean ready(Context c) {
        Boolean cached = readyCache;
        if (cached != null) return cached;
        boolean ok = dataInstalled(c) && gameCurrent(c);
        readyCache = ok;
        return ok;
    }

    static void invalidate() {
        readyCache = null;
    }

    static boolean dataInstalled(Context c) {
        File ext = c.getExternalFilesDir(null);
        if (ext == null) return false;
        try {
            String first = new String(Files.readAllBytes(new File(ext, "data/data_installed.txt").toPath()),
                    StandardCharsets.UTF_8).split("\n", 2)[0].trim();
            return DATA_MARKER.equals(first) && new File(ext, "data/game/default.xex").isFile();
        } catch (Exception e) {
            return false;
        }
    }

    private static File gameInfo(Context c) {
        return new File(c.getFilesDir(), "game.txt");
    }

    /**
     * files/libgtav_game.so serve para este APK: mesmo hash da libgtav_fast.so, ou mesma chave abi (ou uma
     * libgtav_fast.so antiga listada como compatível no asset). Nos dois últimos casos reescreve o game.txt.
     * Chamada pela SetupActivity (reflexão) antes de ela decidir se pede a compilação.
     */
    static boolean gameCurrent(Context c) {
        try {
            if (!new File(c.getFilesDir(), "libgtav_game.so").isFile()) return false;
            File info = gameInfo(c);
            String text = new String(Files.readAllBytes(info.toPath()), StandardCharsets.UTF_8);
            String shell = null, abi = null;
            for (String l : text.split("\n")) {
                if (l.startsWith("shell ")) shell = l.substring(6).trim();
                if (l.startsWith("abi ")) abi = l.substring(4).trim();
            }
            String mine = sha256(new File(c.getApplicationInfo().nativeLibraryDir, "libgtav_fast.so"));
            if (mine.equals(shell)) return true;
            String[] want = abiAsset(c);  // {abi, compat...}
            if (want == null || shell == null) return false;
            boolean same = want[0].equals(abi);
            for (int i = 1; i < want.length && !same; i++) same = want[i].equals(shell);
            if (!same) return false;
            write(info, text, mine, want[0]);
            Log.i(TAG, "biblioteca do jogo reaproveitada (abi " + want[0] + "): não precisa compilar de novo");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Depois de uma compilação no aparelho (SetupActivity.buildGame): grava a chave deste APK no game.txt. */
    static void recordAbi(Context c) {
        try {
            String[] want = abiAsset(c);
            File info = gameInfo(c);
            if (want == null || !info.isFile()) return;
            write(info, new String(Files.readAllBytes(info.toPath()), StandardCharsets.UTF_8), null, want[0]);
            invalidate();
        } catch (Exception e) {
            Log.w(TAG, "recordAbi: " + e);
        }
    }

    /** O game.txt com outra linha "shell" (null: a mesma) e a linha "abi". */
    private static void write(File info, String text, String shell, String abi) throws Exception {
        StringBuilder out = new StringBuilder();
        for (String l : text.split("\n")) {
            if (l.isEmpty() || l.startsWith("abi ") || (shell != null && l.startsWith("shell "))) continue;
            out.append(l).append('\n');
        }
        if (shell != null) out.append("shell ").append(shell).append('\n');
        out.append("abi ").append(abi).append('\n');
        Files.write(info.toPath(), out.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** {chave abi deste APK, sha256 de libgtav_fast.so antigas compatíveis...}; null sem o asset. */
    static String[] abiAsset(Context c) {
        try (InputStream in = c.getAssets().open(ABI_ASSET)) {
            java.util.ArrayList<String> v = new java.util.ArrayList<>();
            v.add(null);
            for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                l = l.trim();
                if (l.startsWith("abi ")) v.set(0, l.substring(4).trim());
                else if (l.startsWith("compat ")) v.add(l.substring(7).trim());
            }
            return v.get(0) == null ? null : v.toArray(new String[0]);
        } catch (Exception e) {
            return null;
        }
    }

    static String sha256(File f) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        try (InputStream in = new java.io.FileInputStream(f)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : md.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
