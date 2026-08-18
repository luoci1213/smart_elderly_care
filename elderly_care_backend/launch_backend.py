import subprocess, os, time, shutil, sys

proj = r"C:\Users\qq180\Desktop\2026.7\WoekSpacee\elderly_care_backend"
target = os.path.join(proj, "target")
dst_dir = r"C:\eb_app"
dst  = os.path.join(dst_dir, "app.jar")
java = r"C:\Program Files\Java\jdk1.8.0_131\bin\java.exe"
log  = r"C:\eb_app\backend_run.log"

os.makedirs(dst_dir, exist_ok=True)

def find_jar():
    try:
        for n in os.listdir(target):
            if n.endswith(".jar") and "original" not in n:
                p = os.path.join(target, n)
                try:
                    with open(p, "rb") as f:
                        if f.read(4) == b"PK\x03\x04":
                            return p
                except Exception:
                    pass
    except Exception:
        pass
    return None

found = None
for attempt in range(150):
    found = find_jar()
    if found:
        break
    time.sleep(1)

if not found:
    print("SOURCE JAR NOT ACCESSIBLE after", 150, "retries")
    sys.exit(2)

shutil.copy2(found, dst)
print("copied", found, "->", dst, "size", os.path.getsize(dst))

fout = open(log, "w")
p = subprocess.Popen(
    [java, "-jar", dst, "--server.port=8080"],
    cwd=proj,
    stdout=fout,
    stderr=subprocess.STDOUT,
    creationflags=subprocess.CREATE_NEW_PROCESS_GROUP | subprocess.DETACHED_PROCESS,
)
print("LAUNCHED pid", p.pid)
