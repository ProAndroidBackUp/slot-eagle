# slot-eagle 工程说明

## 一、环境配置

1. **初始化 git 子模块**，安装完成后执行下面命令
    ```
        git submodule init              # 初始化子模块
        git submodule update --remote   # 更新子模块
    ```
2. **首次下载后**，需要配置 `cocos.properties` 文件，步骤如下:
    1. 在此目录下，复制 `cocos.properties.example` 一份到此目录，并将新文件名字命名为 `cocos.properties`
    2. 打开 `cocos.properties` 修改里面的值为自己实际机器的值
3. 完成以下环境安装（如果没有安装好，打包出来的包可能会过大）
    - **安装 Jdk 17**
    - **安装 Android SDK 36**
    - **安装 Android Build Tools 36.0.0**
    - **安装 CMake**
    - **安装 NDK 28.2.13676358**
    - **安装 Android SDK Command-line Tools(latest)**

## 二、渠道包

### Eagle Town:Slots game

- Sunday 测试包
    - 不压缩 so 打包命令: `./gradlew assembleSundayGpDemoRelease -PtargetFlavor=SundayGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true`
    - 压缩 so 打包命令: `./gradlew assembleSundayGpDemoRelease -PtargetFlavor=SundayGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true -PenableLegacyPackaging=true`
- Roc 测试包
    - 不压缩 so 打包命令: `./gradlew assembleRocGpDemoRelease -PtargetFlavor=RocGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true`
    - 压缩 so 打包命令: `./gradlew assembleRocGpDemoRelease -PtargetFlavor=RocGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true -PenableLegacyPackaging=true`
- US 测试包
    - 不压缩 so 打包命令: `./gradlew assembleUsGpDemoRelease -PtargetFlavor=UsGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true`
    - 压缩 so 打包命令: `./gradlew assembleUsGpDemoRelease -PtargetFlavor=UsGpDemo -PccBuildPath=ccbuild/common/release/android -PenableNativeLog=true -PenableLegacyPackaging=true`
- GP 包
    - 打包命令: `./gradlew bundleEagleGpRelease -PtargetFlavor=EagleGp -PccBuildPath=ccbuild/common/release/android`

## 三、签名命令

```
    keytool -genkeypair -keyalg RSA -keysize 4096 -sigalg SHA256withRSA -keystore keystore.jks -alias eagle -storepass eagle.260820 -keypass eagle.260820 -dname "CN=eagle, OU=eagle, O=eagle, L=Mumbai, ST=Maharashtra, C=IN" -validity 10000 -v
```

## 四、生成签名zip命令

```
    java -jar ../../../pepk.jar --keystore=keystore.jks --keystore-pass=eagle.260820 --alias=eagle --key-pass=eagle.260820 --output=eagle_keystore_aab.zip --include-cert --rsa-aes-encryption --encryption-key-path=encryption_public_key.pem
```