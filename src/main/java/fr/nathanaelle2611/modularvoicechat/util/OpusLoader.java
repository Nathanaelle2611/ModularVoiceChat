package fr.nathanaelle2611.modularvoicechat.util;

import net.labymod.opus.OpusCodec;

import java.io.File;
import java.io.IOException;

public class OpusLoader
{

    public static boolean loadOpus()
    {
        try
        {
            loadNatives();
            return true;
        } catch (IOException | LinkageError e)
        {
            Helpers.LOGGER.error("Could not load the Opus native libraries", e);
            return false;
        }
    }

    private static void loadNatives() throws IOException
    {
        final String tmpDir = System.getProperty("java.io.tmpdir");
        File tempLibDir;
        int index = 0;
        // A folder that cannot be deleted is still held by another running game: take the next one.
        do
        {
            tempLibDir = new File(tmpDir, "modularvoicechatopus" + index);
            ++index;
        } while (tempLibDir.exists() && !deleteDir(tempLibDir));
        tempLibDir.mkdir();
        OpusCodec.extractNatives(tempLibDir);
        OpusCodec.loadNative(tempLibDir);
    }

    private static boolean deleteDir(final File file)
    {
        final File[] contents = file.listFiles();
        if (contents != null)
        {
            for (File child : contents)
            {
                deleteDir(child);
            }
        }
        return file.delete();
    }

}
