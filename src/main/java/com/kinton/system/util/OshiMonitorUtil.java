package com.kinton.system.util;

import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;
import oshi.util.Util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * OSHI 系统指标采集工具（从 kinton-common 移植，避免引入过多依赖）
 */
public class OshiMonitorUtil {

    private static final SystemInfo systemInfo = new SystemInfo();
    private static final HardwareAbstractionLayer hal = systemInfo.getHardware();
    private static final OperatingSystem os = systemInfo.getOperatingSystem();

    public static BigDecimal getCpuUsage() {
        CentralProcessor processor = hal.getProcessor();
        long[] prevTicks = processor.getSystemCpuLoadTicks();
        try { Thread.sleep(1000); } catch (Exception ignored) {}
        double usage = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        return BigDecimal.valueOf(usage).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal getMemUsage() {
        GlobalMemory memory = hal.getMemory();
        double usage = (double) (memory.getTotal() - memory.getAvailable()) / memory.getTotal() * 100;
        return BigDecimal.valueOf(usage).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal getDiskUsage() {
        long total = 0;
        long used = 0;
        for (OSFileStore store : os.getFileSystem().getFileStores()) {
            total += store.getTotalSpace();
            used += store.getTotalSpace() - store.getUsableSpace();
        }
        double usage = (double) used / total * 100;
        return BigDecimal.valueOf(usage).setScale(2, RoundingMode.HALF_UP);
    }

    public static double[] getSystemLoad() {
        CentralProcessor processor = hal.getProcessor();
        double[] load = processor.getSystemLoadAverage(3);
        // Windows 无 load average 概念，OSHI 返回 -1，此时置为 0
        for (int i = 0; i < load.length; i++) {
            if (load[i] < 0) load[i] = 0;
        }
        return load;
    }

    public static long[] getNetworkTraffic() {
        long recv = 0, send = 0;
        for (NetworkIF net : hal.getNetworkIFs()) {
            net.updateAttributes();
            recv += net.getBytesRecv();
            send += net.getBytesSent();
        }
        return new long[]{recv, send};
    }

    public static long[] getDiskIoSpeed() {
        // 第1次快照：取当前各磁盘累计字节数
        List<HWDiskStore> disks1 = hal.getDiskStores();
        int n = disks1.size();
        long[] prevRead = new long[n];
        long[] prevWrite = new long[n];
        for (int i = 0; i < n; i++) {
            prevRead[i] = disks1.get(i).getReadBytes();
            prevWrite[i] = disks1.get(i).getWriteBytes();
        }
        Util.sleep(1000);
        // 第2次快照：必须重新调用 getDiskStores() 获取最新计数器
        List<HWDiskStore> disks2 = hal.getDiskStores();
        long readBytes = 0, writeBytes = 0;
        int m = Math.min(disks2.size(), n);
        for (int i = 0; i < m; i++) {
            readBytes += disks2.get(i).getReadBytes() - prevRead[i];
            writeBytes += disks2.get(i).getWriteBytes() - prevWrite[i];
        }
        return new long[]{readBytes, writeBytes};
    }

    public static String getHostName() {
        return os.getNetworkParams().getHostName();
    }
}
