
from pathlib import Path
import zipfile,subprocess,os,re
def run(*args):
    result=subprocess.run([str(x) for x in args],check=True,stdout=subprocess.PIPE,stderr=subprocess.PIPE,encoding="utf-8",errors="replace")
    return result.stdout
def verify(path):
    sdk=Path(os.environ.get("ANDROID_HOME",str(Path.home()/"AppData/Local/Android/Sdk")))
    aapt=sdk/"build-tools/36.0.0/aapt2.exe"
    with zipfile.ZipFile(path) as z:
        assert z.testzip() is None
        names=z.namelist()
        for name in ['AndroidManifest.xml','classes.dex','resources.arsc','res/drawable/ic_paperdot_foreground.xml','res/mipmap-anydpi-v26/ic_launcher.xml','res/mipmap-anydpi-v33/ic_launcher.xml','res/mipmap-anydpi-v26/ic_launcher_round.xml','res/mipmap-anydpi-v33/ic_launcher_round.xml']:
            assert name in names,name
        assert z.read("classes.dex").startswith(b"dex\n")
        for cls in ["Main","Sync","Wire","DotMail"]:
            assert ("Lnet/paperdot/"+cls+";").encode() in z.read("classes.dex")
        for density in ["mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"]:
            for name in ["ic_launcher","ic_launcher_round"]:
                assert f"res/mipmap-{density}-v4/{name}.png" in names
    b=run(aapt,"dump","badging",path)
    assert "package: name='net.paperdot'" in b and "versionCode='5'" in b and "versionName='0.5'" in b
    assert "minSdkVersion:'26'" in b and "targetSdkVersion:'29'" in b
    assert "launchable-activity: name='net.paperdot.Main'" in b
    expected={"INTERNET","ACCESS_NETWORK_STATE","RECEIVE_BOOT_COMPLETED","RECORD_AUDIO"}
    assert set(re.findall(r"uses-permission: name='android.permission.([^']+)'",b))==expected
    m=run(aapt,"dump","xmltree",path,"--file","AndroidManifest.xml")
    icons=run(aapt,"dump","resources",path)
    assert "android:icon" in m and "android:roundIcon" in m
    assert "mipmap/ic_launcher" in icons and "mipmap/ic_launcher_round" in icons
    x=run(aapt,"dump","xmltree",path,"--file","res/mipmap-anydpi-v33/ic_launcher.xml")
    assert "monochrome" in x
    print("Manifest, DEX, launcher resources, API versions and permission set verified")
if __name__=="__main__":verify(Path("PaperDot.apk"))
