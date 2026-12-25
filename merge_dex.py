"""Merge compiled resources and DEX without altering their content."""
import sys, zipfile
from pathlib import Path
p=Path(sys.argv[1])
with zipfile.ZipFile(p/"resource.apk","a",zipfile.ZIP_DEFLATED) as z:
    if "classes.dex" in z.namelist():
        raise ValueError("duplicate dex")
    z.write(p/"classes.dex","classes.dex")
