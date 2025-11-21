# Java 21 Migration - ARM Compatibility Notes for Raspberry Pi 3

## Overview
This document outlines important considerations for deploying the Java 21 migrated StorageSystem application on Raspberry Pi 3 hardware.

## JavaFX 21 on ARM Architecture

### JavaFX ARM Builds Availability
- **JavaFX 21 for ARM**: The application now uses JavaFX 21.0.1, which requires ARM-compatible builds
- **Gluon JavaFX Ports**: Verify availability of JavaFX 21 ARM builds from Gluon at https://gluonhq.com/products/javafx/
- **Important**: Oracle no longer includes JavaFX in their ARM JDK distributions, requiring separate JavaFX installation

### Current Setup Requirements (from README.md)
The original Java 8 setup documented in README.md (lines 78-82) required:
1. Installing Oracle Java ARM version
2. Removing other Java installations
3. Downloading JavaFX Embedded SDK from Gluon
4. Extracting JavaFX components into Oracle Java folders

### Java 21 Migration Impact
With Java 21 and the module system:
- The application now uses the Java Platform Module System (JPMS)
- Module dependencies are declared in `module-info.java`
- JavaFX modules must be available on the module path, not just the classpath

## Recommended Deployment Approaches

### Option 1: Liberica JDK Full (Recommended)
**BellSoft Liberica JDK Full** includes JavaFX for ARM and is the easiest deployment option:
- Download from: https://bell-sw.com/pages/downloads/
- Select: Liberica JDK 21 Full version for ARM 32-bit or ARM 64-bit (depending on your Pi OS)
- Includes JavaFX modules pre-integrated
- No need for separate JavaFX installation
- Fully compatible with the module system

### Option 2: Azul Zulu with JavaFX
Azul Zulu offers JDK builds with bundled JavaFX for ARM:
- Download from: https://www.azul.com/downloads/?package=jdk-fx
- Select: Zulu JDK 21 FX for ARM
- Similar to Liberica, includes JavaFX pre-integrated

### Option 3: Manual JavaFX Installation
If using standard OpenJDK or Amazon Corretto:
1. Install Java 21 for ARM
2. Download JavaFX 21 ARM SDK from Gluon
3. Configure module path to include JavaFX modules
4. Run with: `java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar StoreManagement.jar`

## GPU Memory Configuration

### Graphics Memory Settings (from README.md lines 85-89)
The application requires sufficient GPU memory for JavaFX rendering:
- **Minimum**: 512 MB GPU memory (for Raspberry Pi 3)
- **Configuration**: Edit `/boot/config.txt` (requires sudo)
- **Setting**: Change or add `gpu_mem=512`
- **Note**: Insufficient GPU memory causes black screen or incorrectly styled UI elements

### Additional Display Configuration
From README.md, other display settings that may need adjustment:
- **Overscan**: Uncomment `disable_overscan=0` in `/boot/config.txt` to remove black borders
- **HDMI Resolution**: Set `hdmi_group=2` (for monitors) and appropriate `hdmi_mode` for your display
- **Resolution**: For 1024x600 display (Tontec 7"), verify correct hdmi_mode setting

## Build and Deployment Process

### Building the Application
1. Build on development machine with Java 21:
   ```bash
   mvn clean package
   ```
2. The maven-shade-plugin creates an uber JAR with all dependencies
3. Transfer the JAR to Raspberry Pi

### Running on Raspberry Pi
With Liberica JDK Full or Azul Zulu FX:
```bash
java -jar StoreManagement-0.0.1-SNAPSHOT.jar
```

With standard JDK + manual JavaFX:
```bash
java --module-path /path/to/javafx-sdk-21/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar StoreManagement-0.0.1-SNAPSHOT.jar
```

## Testing Checklist

Before deploying to production on Raspberry Pi:
- [ ] Verify Java 21 ARM JDK is installed (preferably Liberica Full or Azul Zulu FX)
- [ ] Confirm JavaFX 21 ARM libraries are available
- [ ] Check GPU memory setting in `/boot/config.txt` (gpu_mem=512)
- [ ] Verify display resolution settings (hdmi_group, hdmi_mode)
- [ ] Test barcode scanner USB connectivity
- [ ] Verify printer connectivity for printing functionality
- [ ] Test JSON save/load functionality
- [ ] Confirm Apache web server integration still works

## Module System Considerations

The application now uses the Java Platform Module System with the following module dependencies:
- `javafx.controls` - JavaFX UI controls
- `javafx.fxml` - FXML support for UI layouts
- `java.desktop` - Required for javax.print (printing functionality)
- `com.google.gson` - JSON serialization (automatic module)
- `org.apache.logging.log4j` - Logging API (automatic module)
- `org.apache.logging.log4j.core` - Logging implementation (automatic module)

The `gui` package is opened to `javafx.fxml` for FXML reflection access.

## Known Issues and Limitations

1. **Automatic Modules**: Gson and Log4j are automatic modules (no module-info), which may cause warnings but should work correctly
2. **ARM Performance**: Java 21 may have different performance characteristics on ARM compared to Java 8
3. **JavaFX Version Compatibility**: Ensure all JavaFX modules are version 21.0.1 or compatible

## References

- Gluon JavaFX Downloads: https://gluonhq.com/products/javafx/
- BellSoft Liberica JDK: https://bell-sw.com/pages/downloads/
- Azul Zulu with JavaFX: https://www.azul.com/downloads/?package=jdk-fx
- Raspberry Pi Configuration: https://www.raspberrypi.org/documentation/configuration/config-txt.md
- Original README.md: See lines 78-89 for historical JavaFX ARM setup
