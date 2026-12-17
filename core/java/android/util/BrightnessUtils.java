package android.util;

import android.annotation.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.util.Objects;

/**
 * 亮度文件相关工具
 *
 * @hide
 */
public class BrightnessUtils {

    private static final String TAG = "BrightnessUtils";

    private BrightnessUtils() {
        // 不允许实例化，编译时会检测
    }

    /**
     * @return 屏幕亮度控制文件
     * @hide
     */
    @Nullable
    public static File getBrightnessFile() {
        // mix3(perseus) redmi-note-8(ginkgo)
        String brightnessPath = "/sys/class/backlight/panel0-backlight/brightness";
        File brightnessFile = new File(brightnessPath);
        // oppo r9sk
        if (!brightnessFile.isFile()) {
            brightnessPath = "/sys/class/backlight/lm3697/brightness";
            brightnessFile = new File(brightnessPath);
        }
        if (!brightnessFile.isFile()) {
            return null;
        }
        return brightnessFile;
    }

    /**
     * @param blank 是否是黑屏，否在亮屏
     * @hide
     */
    public static void switchBlankScreen(boolean blank) {
        File brightnessFile = getBrightnessFile();
        if (Objects.isNull(brightnessFile)) {
            return;
        }
        String targetValue = blank ? "0" : "800";
        try {
            // brightness reports the requested value, not whether the panel applied it.
            // Always send zero, even if an earlier backlight request already reads as zero.
            if (!blank) {
                try (BufferedReader reader = new BufferedReader(new FileReader(brightnessFile))) {
                    if (targetValue.equals(reader.readLine())) {
                        return;
                    }
                }
            }
            // 写入新值
            try (FileOutputStream fos = new FileOutputStream(brightnessFile)) {
                fos.write(targetValue.getBytes());
                fos.flush();
            }
        } catch (Exception e) {
            Slog.e(TAG, "switchBlankScreen error", e);
        }
    }

}
