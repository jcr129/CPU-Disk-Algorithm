ICS26012 – Operating Systems | Section 3ITH | Group 2

Repository: https://github.com/jcr129/CPU-Disk-Algorithm

| Member | Algorithm | Type | File |

| Anciro, Gwyneth Amber | Priority (Preemptive) | CPU – preemptive | `src/scheduler/cpu/PriorityPreemptiveScheduler.java` |
| Sunga, Riley D. | Shortest Job First (SJF) | CPU – non-preemptive | `src/scheduler/cpu/SjfScheduler.java` |
| Reyes, Joaquin Carlos | First-Come, First-Served (FCFS) | Disk | `src/scheduler/disk/FcfsDiskScheduler.java` |
| Ferrer, Johann Sebastian | C-LOOK | Disk | `src/scheduler/disk/CLookScheduler.java` |

## Requirements
- Windows / Linux / macOS
- Java Runtime Environment / Java SDK
- Visual Studio Code / Eclipse IDE / Online Compiler


## How to run
1. Ensure that Java Runtime Environment and JDK is installed in the system
2. Extract the .zip file to any folder. The folder should contain OSScheduler.jar, along with the src folder, the test folder, and the README.md.
3. Double-click the OSScheduler.jar.
4. The main menu appears and choose the algorithm of your choice to simulate.


## How to build from source

javac --release 8 -d out src/scheduler/*.java src/scheduler/cpu/*.java src/scheduler/disk/*.java src/scheduler/ui/*.java
jar cfm OSScheduler.jar manifest.txt -C out .


## How to run the tests (expected vs actual)

javac -cp out -d test-out test/RunTests.java
java -cp out:test-out RunTests        (Windows: use ; instead of :)


## Project structure

src/scheduler/Main.java            main window + main menu (integration)
src/scheduler/cpu/CpuScheduler     shared interface for CPU modules
src/scheduler/cpu/CpuResult        Gantt chart + all CPU formulas
src/scheduler/disk/DiskScheduler   shared interface for disk modules
src/scheduler/disk/DiskResult      head path + head movement formulas
src/scheduler/ui/                  screens (no algorithm logic here)
src/scheduler/ui/SampleData.java   data for "Load Sample Data" (replace with facilitator's sets)
test/RunTests.java                 hand-solved answers checked against the program

## Conventions followed (Section 4.3)
- Time starts at 0, whole time units, context switch = 0. Idle CPU time is shown in the Gantt chart.
- CPU ties: earlier arrival first, then lower PID.
- Priority: lower number = higher priority, no aging. Preempts only if the new priority is strictly higher.
- Turnaround = Completion − Arrival; Waiting = Turnaround − Burst; Response = First CPU time − Arrival.
- Total time = time 0 to the last completion. Utilization = busy ÷ total × 100. Throughput = processes ÷ total.
- Disk cylinders 0 to N−1 (default N = 200). Head movement = sum of |next − current| from the initial head.
- Duplicate requests are served consecutively (zero movement).
- C-LOOK turns at the last pending request; the return jump is counted in total head movement and shown in the path.
- Average seek distance = total head movement ÷ number of requests.
