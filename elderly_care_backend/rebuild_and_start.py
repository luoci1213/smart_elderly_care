import os, ctypes, subprocess, time

backend_dir = os.path.dirname(os.path.abspath(__file__))
target = os.path.join(backend_dir, 'target')

java = r"C:\Program Files\Java\jdk1.8.0_131\bin\java.exe"
maven_home = r"C:\Maven\apache-maven-3.9.9"
cp = os.path.join(maven_home, "boot", "plexus-classworlds-2.8.0.jar")
m2conf = os.path.join(maven_home, "bin", "m2.conf")

# Step 1: clear readonly bits on target tree
if os.path.exists(target):
    print("Clearing readonly bits on target...")
    for root, dirs, files in os.walk(target):
        for name in files + dirs:
            p = os.path.join(root, name)
            try:
                ctypes.kernel32.SetFileAttributesW(p, 0x80)
            except:
                pass
    # Step 2: rename target to target_old_timestamp
    ts = int(time.time())
    new_name = os.path.join(backend_dir, f"target_old_{ts}")
    print(f"Renaming target -> {new_name}")
    os.rename(target, new_name)
    print("Rename done")
else:
    print("No existing target dir, skipping rename")

# Step 3: Maven package
cmd = [
    java, "-cp", cp,
    f"-Dclassworlds.conf={m2conf}",
    f"-Dmaven.home={maven_home}",
    f"-Dmaven.multiModuleProjectDirectory={backend_dir}",
    "org.codehaus.plexus.classworlds.launcher.Launcher",
    "package", "-o", "-DskipTests"
]
print(f"Running Maven package...")
print(" ".join(cmd))
r = subprocess.run(cmd, cwd=backend_dir, capture_output=True, timeout=300)
print("Return code:", r.returncode)
# Print last 2000 chars of stdout
out = r.stdout.decode('utf-8', errors='replace')[-3000:] if r.stdout else ""
print("STDOUT (tail):", out)
err = r.stderr.decode('utf-8', errors='replace')[-2000:] if r.stderr else ""
if err:
    print("STDERR (tail):", err)

# Check jar
jar = os.path.join(target, "elderly-care-backend-1.0.0.jar")
if os.path.exists(jar):
    print(f"JAR exists: {jar} ({os.path.getsize(jar)} bytes)")
else:
    print("JAR NOT FOUND!")
    # list target
    try:
        print("Target contents:", os.listdir(target))
    except:
        pass
