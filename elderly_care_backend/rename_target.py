import os, ctypes, time, sys

base = r"C:\Users\qq180\Desktop\2026.7\WoekSpacee\elderly_care_backend"
target = os.path.join(base, "target")

def clear_ro(p):
    try:
        ctypes.kernel32.SetFileAttributesW(p, 0x80)  # FILE_ATTRIBUTE_NORMAL
    except Exception:
        pass

if os.path.isdir(target):
    for root, dirs, files in os.walk(target):
        for name in dirs + files:
            clear_ro(os.path.join(root, name))
    ts = time.strftime("%Y%m%d%H%M%S")
    new = os.path.join(base, "target_old_" + ts)
    os.rename(target, new)
    print("renamed target ->", new)
else:
    print("no target dir, will create fresh")
