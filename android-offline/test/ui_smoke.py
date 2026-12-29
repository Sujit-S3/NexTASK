import subprocess,time,xml.etree.ElementTree as E,re
P="com.surya.nextask.personal"
def adb(*args):return subprocess.check_output(["adb",*args],text=True)
def nodes():
 adb("shell","uiautomator","dump","/sdcard/nextask-ui.xml")
 return list(E.fromstring(adb("shell","cat","/sdcard/nextask-ui.xml")).iter("node"))
def locate(label):
 for _ in range(8):
  for n in nodes():
   if n.get("text")==label or n.get("content-desc")==label:
    b=list(map(int,re.findall(r"\d+",n.get("bounds",""))))
    if len(b)==4:return str((b[0]+b[2])//2),str((b[1]+b[3])//2)
  time.sleep(1)
 raise RuntimeError("Cannot find "+label)
def tap(label):adb("shell","input","tap",*locate(label));time.sleep(.5)
def expect(label):locate(label)
adb("shell","am","start","-n",P+"/.MainActivity")
expect("Your task workspace")
tap("+  New task")
tap("Title")
adb("shell","input","text","Synthetic%ssmoke%stask")
adb("shell","input","keyevent","4")
tap("Save")
expect("Synthetic smoke task")
expect("1 tasks  ·  0 completed")
tap("Next status")
expect("in-progress  •  MEDIUM")
adb("shell","am","force-stop",P)
adb("shell","am","start","-n",P+"/.MainActivity")
expect("Synthetic smoke task")
expect("in-progress  •  MEDIUM")
tap("Delete")
expect("Delete task?")
tap("Delete")
expect("0 tasks  ·  0 completed")
print("Native UI creation, status transition, restart persistence and confirmed deletion passed.")
