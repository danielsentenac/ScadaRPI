/*
 * This Class is used for Operation (mode algorithms)
 */
import com.genlogic.*;
import java.util.*;
import java.lang.System;
import java.text.DecimalFormat;

import java.util.logging.Logger;
import java.util.logging.Level;

import javax.swing.JFrame;
import java.awt.event.*;
import java.awt.Frame;
import java.awt.Dimension;
import java.awt.Container;
import java.awt.GridLayout;

import java.lang.Math;

public class Operation implements DataTypes, Runnable  {

    private static final long serialVersionUID = 354054054055L;
    private Thread thread;
    private static final Logger logger = Logger.getLogger("Main");
    public DeviceManager deviceManager;
    private OpMode mode = OpMode.IDLE;
    private double time = 0;
    private double acqTime = 0;
    private double timeInter = 0;
    private int cycleFreq; 
    private long startTime = 0;
    private long startAcqTime = -1;
    private long lastIncrementTime = 0;
    private Target[] targets = null;

    private static final String STATE_FILE = "operation.properties"; // In the panel directory
    private static final long PUMP_RETRY_MS = 10000;  // Pump: resend a command not executed after 10 s
    private static final long RETRY_MS = 20000;       // Counters: resend a command not executed after 20 s
    private static final long SLOW_RETRY_MS = 60000;  // After FAST_ATTEMPTS, or without communication: every 60 s
    private static final int FAST_ATTEMPTS = 5;
    private static final long STARTUP_WAIT_MS = 30000; // Wait for the first readings of the instruments
    // The counters (9000 series) have no pump: a sample started before the flow of the scroll pump
    // is established gets a "Flow error" in its record (error status 41033), kept for the whole sample.
    private static final long PUMP_SETTLE_MS = 30000;      // Pump ON for this long before the counters are started
    private static final long COUNTER_STOP_WAIT_MS = 60000; // Pump stopped at the latest this long after the counters stop command

    // Steps of a run: pump started -> (flow established) counters started -> counters stopped -> pump stopped
    private static final int PH_NONE = 0, PH_PUMP_START = 1, PH_RUNNING = 2, PH_STOPPING = 3;
    private int phase = PH_NONE;
    private long stopReqTime = 0;
    private boolean resendStop = false;
   
    

    public Operation (DeviceManager _deviceManager, int _cycleFreq) {

       deviceManager = _deviceManager;
       cycleFreq = _cycleFreq;
      
       // Resume the programmation that was running before the restart, if any
       restoreState();

       // Start thread
       this.doStart();
    }

    public void doStart() {
      thread = new Thread(this);
      thread.start();
    }

    public void doStop() {
        if (thread != null) thread.interrupt();
        // Change the states of variable
        thread = null;
   }
   
   public void setMode(OpMode _mode) {
      mode = _mode;
      saveState();
    }
    
    public void setAcqTime(int _acqTime) {
      System.out.println("Operation::setAcqTime> Set AcqTime = " + _acqTime);
      acqTime = (double) _acqTime;
      Device m3 = deviceManager.getDevice("M3");
      DataElement acqtime = m3.getDataElement("ACQTIME");
      acqtime.value = acqTime;
      if ( mode == OpMode.START ) saveState();
    }
    
    public void setTimeInter(int _timeInter) {
      logger.finer("Operation::setTimeInter> Set TimeInter = " + _timeInter);
      timeInter = (double) _timeInter;
      Device m3 = deviceManager.getDevice("M3");
      DataElement timeinter = m3.getDataElement("TIMEINTER");
      timeinter.value = timeInter;
      if ( mode == OpMode.START ) saveState();
    }
    
    public void setTime(double _time) {
      time = _time;
      Device m3 = deviceManager.getDevice("M3");
      DataElement timev = m3.getDataElement("TIME");
      timev.value = time / 1000;
    }
    
    double getTime() {
       return time;
    }
    
    double getAcqTime() {
       return acqTime;
    }
    
    double getTimeInter() {
       return timeInter;
    }

    
    /*
     * One instrument driven by the acquisition programmation (scroll pump or particle counter),
     * with the command it must execute and the status that proves it did.
     */
    private class Target {
       Device device;
       DataElement cmd;       // TRIGGER element (PUMPONOFF or STARTSTOP): 1 = start, 2 = stop
       DataElement status;    // PUMPST (1 = ON, 2 = OFF) or ST (counter state)
       DataElement com;       // COMST (0 = communication OK)
       boolean isPump;
       boolean seen = false;      // has answered at least once since the program started
       double wanted = 0;         // 0 = nothing requested, 1 = start, 2 = stop
       boolean confirmed = true;  // the status shows that the wanted command was executed
       int attempts = 0;
       long lastSent = 0;
       long requestTime = 0;
       long confirmTime = 0;
    }

    private Target[] getTargets() {
       if ( targets != null ) return targets;
       ArrayList<Target> list = new ArrayList<Target>();
       // The pump first: it creates the flow for all counters
       Device m3 = deviceManager.getDevice("M3");
       if ( m3 != null && m3.getDataElement("PUMPONOFF") != null ) {
          Target t = new Target();
          t.device = m3; t.isPump = true;
          t.cmd = m3.getDataElement("PUMPONOFF");
          t.status = m3.getDataElement("PUMPST");
          t.com = m3.getDataElement("COMST");
          list.add(t);
       }
       for (int i = 1; i <= 8; i++) {
          Device pc = deviceManager.getDevice("PC" + i);
          if ( pc == null || pc.getDataElement("STARTSTOP") == null ) continue;
          Target t = new Target();
          t.device = pc; t.isPump = false;
          t.cmd = pc.getDataElement("STARTSTOP");
          t.status = pc.getDataElement("ST");
          t.com = pc.getDataElement("COMST");
          list.add(t);
       }
       targets = list.toArray(new Target[0]);
       return targets;
    }

    private boolean comOk(Target t) {
       return ( t.com == null || t.com.value == 0 );
    }

    // true when the instrument status shows that the wanted command has been executed
    private boolean isExecuted(Target t) {
       if ( t.status == null || !comOk(t) ) return false;
       int st = (int) t.status.value;
       if ( t.isPump ) // PUMPST: 1 = ON, 2 = OFF, 255 = unknown
          return ( t.wanted == 1 ) ? ( st == 1 ) : ( st == 2 );
       // Counter ST: 1 = Stopping, 2 = Stopped, 255 = unknown, all other values = running
       if ( st == 255 ) return false;
       boolean stopped = ( st == 1 || st == 2 );
       return ( t.wanted == 1 ) ? !stopped : stopped;
    }

    private void sendCommand(Target t) {
       t.cmd.setvalue = t.wanted;
       synchronized (t.device.commandSetQueue) {
          if ( !t.device.commandSetQueue.contains(t.cmd) )
             t.device.commandSetQueue.add(t.cmd);
       }
       t.attempts++;
       t.lastSent = System.currentTimeMillis();
    }

    // Send a start (1) or stop (2) command to the pump or to all counters; checkCommands() follows it up
    private void request(boolean pump, double value) {
       long now = System.currentTimeMillis();
       for (Target t : getTargets()) {
          if ( t.isPump != pump ) continue;
          t.wanted = value;
          t.confirmed = false;
          t.attempts = 0;
          t.requestTime = now;
          logger.fine("Operation::request> Send command " + t.device.name + " " + t.cmd.name + " " + value);
          sendCommand(t);
       }
    }

    // true when every installed instrument of the group has executed the given command
    private boolean allExecuted(boolean pump, double value) {
       for (Target t : getTargets()) {
          if ( t.isPump != pump || !t.seen ) continue;
          if ( t.wanted != value || !t.confirmed ) return false;
       }
       return true;
    }

    /*
     * Steps of a run that depend on the instruments:
     * the counters are started once the pump has been ON long enough for the flow to be established,
     * and the pump is stopped once the counters are stopped.
     */
    private void advancePhase() {
       long now = System.currentTimeMillis();
       if ( phase == PH_PUMP_START && mode == OpMode.START ) {
          Target pump = null;
          for (Target t : getTargets()) if ( t.isPump ) pump = t;
          if ( pump == null || ( pump.wanted == 1 && pump.confirmed && now - pump.confirmTime >= PUMP_SETTLE_MS ) ) {
             logger.fine("Operation:advancePhase> Pump ON and flow established: start the counters");
             request(false, 1);
             startAcqTime = now;
             phase = PH_RUNNING;
             saveState();
          }
       }
       else if ( phase == PH_STOPPING ) {
          boolean stopped = allExecuted(false, 2);
          if ( stopped || now - stopReqTime >= COUNTER_STOP_WAIT_MS ) {
             if ( stopped ) logger.fine("Operation:advancePhase> Counters stopped: stop the pump");
             else logger.warning("Operation:advancePhase> Counters not all stopped after " + COUNTER_STOP_WAIT_MS / 1000 + " s: stop the pump anyway");
             request(true, 2);
             phase = PH_NONE;
          }
       }
    }

    /*
     * Check that the last start/stop command was executed by each instrument, looking at its status.
     * A command that was not executed is sent again, until the status shows it was.
     */
    private void checkCommands() {
       long now = System.currentTimeMillis();
       for (Target t : getTargets()) {
          if ( comOk(t) && t.status != null && (int) t.status.value != 255 ) t.seen = true;
          if ( t.wanted == 0 || t.confirmed ) continue;
          String what = t.device.name + " " + t.cmd.name + ( t.wanted == 1 ? " START" : " STOP" );
          if ( isExecuted(t) ) {
             t.confirmed = true;
             t.confirmTime = now;
             if ( t.attempts > 1 )
                logger.warning("Operation::checkCommands> " + what + " executed after " + t.attempts
                               + " attempts (" + (now - t.requestTime) / 1000 + " s)");
             else
                logger.fine("Operation::checkCommands> " + what + " executed");
             continue;
          }
          // An instrument that never answered since the program started is not installed:
          // it got the command once, it is sent again only if the instrument shows up
          if ( !t.seen ) continue;
          // The pump creates the flow: it is retried faster than the counters
          long delay = t.isPump ? PUMP_RETRY_MS : RETRY_MS;
          if ( !comOk(t) || t.attempts > FAST_ATTEMPTS ) delay = SLOW_RETRY_MS;
          if ( now - t.lastSent < delay ) continue;
          boolean pending;
          synchronized (t.device.commandSetQueue) {
             pending = t.device.commandSetQueue.contains(t.cmd);
          }
          if ( pending ) continue; // still waiting to be sent by the device thread
          if ( t.attempts <= FAST_ATTEMPTS || t.attempts % 20 == 0 )
             logger.warning("Operation::checkCommands> " + what + " NOT executed (status=" + (int) t.status.value
                            + ", com " + ( comOk(t) ? "OK" : "ERROR" ) + "), sending it again, attempt " + (t.attempts + 1));
          sendCommand(t);
       }
    }

    private boolean stopAcquisition() {
    
       logger.fine("Operation:stopAcquisition> Stop Acquisition");
       
       // Stop the counters; the pump is stopped once they are (advancePhase)
       request(false, 2);
       phase = PH_STOPPING;
       stopReqTime = System.currentTimeMillis();
       
       startAcqTime = -1;
       lastIncrementTime = System.currentTimeMillis() - (long)acqTime;
       saveState();
       
       return true;
       
    }
    
    private boolean startAcquisition() {
    
       logger.fine("Operation:startAcquisition> Start Acquisition");
       
       // Start the pump; the counters are started once the flow is established (advancePhase),
       // the acquisition time is counted from that moment
       request(true, 1);
       phase = PH_PUMP_START;
       
       startAcqTime = -1;
       lastIncrementTime = -1;
       saveState();
       
       return true;
    }

    /*
     * Text for the acquisition programmation panel: when the next run starts
     * (or when the current one ends).
     */
    public String getNextRunString() {
       if ( mode != OpMode.START )
          return "NEXT RUN : --  (programmation stopped)";
       if ( startTime == 0 )
          return "NEXT RUN : starting";
       long now = System.currentTimeMillis();
       java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("HH:mm:ss");
       if ( startAcqTime >= 0 ) { // Acquisition running
          long end = startAcqTime + (long)(acqTime*1000);
          long next = end + (long)(timeInter*1000);
          return "NEXT RUN : " + fmt.format(new Date(next)) + "  (in " + duration(next - now) + ")";
       }
       if ( lastIncrementTime > 0 ) { // Waiting for the next run
          long next = lastIncrementTime + (long)(timeInter*1000);
          return "NEXT RUN : " + fmt.format(new Date(next)) + "  (in " + duration(next - now) + ")";
       }
       return ( phase == PH_PUMP_START ) ? "NEXT RUN : now (pump starting)" : "NEXT RUN : starting";
    }

    /*
     * Text for the acquisition programmation panel: result of the check of the last commands.
     */
    public String getCommandCheckString() {
       boolean pump = false, any = false;
       int counters = 0;
       for (Target t : getTargets()) {
          if ( t.wanted != 0 ) any = true;
          if ( t.wanted == 0 || t.confirmed || !t.seen ) continue;
          if ( t.attempts < 2 ) continue; // first command still being executed
          if ( t.isPump ) pump = true; else counters++;
       }
       if ( !any ) return "";
       if ( !pump && counters == 0 ) return "COMMANDS EXECUTED";
       String str = "RESENDING: ";
       if ( pump ) str += "PUMP";
       if ( pump && counters > 0 ) str += " + ";
       if ( counters > 0 ) str += counters + " COUNTER" + ( counters > 1 ? "S" : "" );
       return str;
    }

    private String duration(long ms) {
       long s = Math.max(0, ms / 1000);
       return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    /*
     * The programmation (times and START/STOP state) is saved, so that it is resumed
     * after a restart of the program or of the Raspberry.
     */
    private void saveState() {
       try {
          Properties prop = new Properties();
          prop.setProperty("acqTime", Integer.toString((int) acqTime));
          prop.setProperty("timeInter", Integer.toString((int) timeInter));
          prop.setProperty("running", Boolean.toString(mode == OpMode.START));
          // Where the schedule stands, so that a restart does not shift it
          prop.setProperty("startTime", Long.toString(startTime));
          prop.setProperty("startAcqTime", Long.toString(startAcqTime));
          prop.setProperty("lastIncrementTime", Long.toString(lastIncrementTime));
          java.io.FileOutputStream out = new java.io.FileOutputStream(STATE_FILE);
          try { prop.store(out, "Acquisition programmation (written by Operation.java)"); }
          finally { out.close(); }
       }
       catch (Exception ex) {
          logger.log(Level.WARNING, "Operation::saveState> " + ex.getMessage());
       }
    }

    private void restoreState() {
       java.io.File f = new java.io.File(STATE_FILE);
       if ( !f.exists() ) return;
       try {
          Properties prop = new Properties();
          java.io.FileInputStream in = new java.io.FileInputStream(f);
          try { prop.load(in); }
          finally { in.close(); }
          int a = Integer.parseInt(prop.getProperty("acqTime", "0").trim());
          int t = Integer.parseInt(prop.getProperty("timeInter", "0").trim());
          boolean running = Boolean.parseBoolean(prop.getProperty("running", "false").trim());
          if ( running && a > 0 ) {
             acqTime = a;
             timeInter = t;
             Device m3 = deviceManager.getDevice("M3");
             m3.getDataElement("ACQTIME").value = acqTime;
             m3.getDataElement("TIMEINTER").value = timeInter;
             logger.info("Operation::restoreState> Resuming the acquisition programmation: acqTime=" + a + " s, timeInter=" + t + " s");
             // Take the schedule where it was (a first run starts at once if it is unknown or overdue)
             long now = System.currentTimeMillis();
             long st = Long.parseLong(prop.getProperty("startTime", "0").trim());
             long sa = Long.parseLong(prop.getProperty("startAcqTime", "-1").trim());
             long li = Long.parseLong(prop.getProperty("lastIncrementTime", "-1").trim());
             if ( st > 0 && st <= now && sa <= now && li <= now && ( sa >= 0 || li > 0 ) ) {
                startTime = st;
                startAcqTime = sa;
                lastIncrementTime = li;
                if ( sa >= 0 ) phase = PH_RUNNING;  // restarted during a run: it ends at its normal time
                else resendStop = true;             // restarted between two runs: make sure everything is stopped
             }
             mode = OpMode.START;
             logger.info("Operation::restoreState> " + getNextRunString());
          }
       }
       catch (Exception ex) {
          logger.log(Level.WARNING, "Operation::restoreState> " + ex.getMessage());
       }
    }
    
    private boolean operationStopRamp() {
       logger.finer("Operation:operationStopRamp> Stop Acquisition using acqTime=" + String.valueOf(acqTime) + 
       							", and timeInter=" + String.valueOf(timeInter));
       // Stop Acquisition
       stopAcquisition();
       // The acquisition time and the interval are kept: START after STOP runs the same programmation again
       setTime(0);
       // Resetting all parameters and switch to IDLE state
       mode = OpMode.IDLE;
       startTime = 0;
       startAcqTime = -1;
       lastIncrementTime = -1;
       time = 0;
     
       return true;
    }
    
    private boolean operationStartRamp() {
       logger.finer("Operation:operationStartRamp> Start Ramp Operation using acqTime=" + String.valueOf(acqTime) + 
       							", and timeInter=" + String.valueOf(timeInter));
       // Check if acqTime is reached
       long curTimeAcq = System.currentTimeMillis();
       if ( (curTimeAcq > startAcqTime + (long)(acqTime*1000)) && (startAcqTime >= 0) ) {
          logger.fine("Operation:operationStartRamp>  Stop Acquisition at time=" + String.valueOf(curTimeAcq) + "  (startAcqTime=" + String.valueOf(startAcqTime) + ")");
          // Stop Acquisition
          stopAcquisition();
          return true;
       }
       
       // If interval time is passed, start acquisition again
       long curTime = System.currentTimeMillis();
       logger.finer("Operation:operationStartRamp> Current time " + String.valueOf(curTime) + " compared to lastIncrementTime " + String.valueOf(lastIncrementTime));
       if ( curTime > (lastIncrementTime + (long) (timeInter*1000)) && ( lastIncrementTime >= 0) ) {
          logger.fine("Operation:operationStartRamp> Start Acquisition at time=" + String.valueOf(curTime) + "  (lastIncrementTime=" + String.valueOf(lastIncrementTime) + ")");
          // Start acquisition
          startAcquisition();
       }
       return true;
    }

    public void run () {
       boolean isOk = false;
       try {  
          Device m3 = deviceManager.getDevice("M3");
          DataElement rearmst = m3.getDataElement("REARMST");
          // Let the device threads read every instrument once, so that the status values are real ones
          Thread.sleep(STARTUP_WAIT_MS);
          if ( resendStop ) {
             request(false, 2);
             phase = PH_STOPPING;
             stopReqTime = System.currentTimeMillis();
          }
          while (true) {             
             switch (mode) {
                case START: /* Set initial time and start ramp */ 
                            if ( acqTime <= 0 ) { // No acquisition time: nothing to run (it would switch the pump on and off endlessly)
                                logger.warning("Operation::run> START refused: the acquisition time is 0");
                                mode = OpMode.IDLE;
                                saveState();
                                break;
                            }
                            if ( startTime == 0 ) {
                                logger.fine("Operation::run> START Ramp");
                                startTime = System.currentTimeMillis();
                                lastIncrementTime = 0;
                            }
                            isOk = operationStartRamp();
                            // RUN TIME: time since the start of the current run, 0 between two runs
                            setTime( ( startAcqTime >= 0 ) ? (double)(System.currentTimeMillis() - startAcqTime) : 0. );
                            break;
                case STOP: /* Stop ramp */
                           isOk = operationStopRamp(); 
                           break;
                case IDLE: /* Do nothing */ 
                           break;
             }
             // Check that the commands were executed, send again those that were not
             try {
                checkCommands();
                advancePhase();
             }
             catch (Exception ex) {
                logger.log(Level.WARNING, "Operation::run> checkCommands: " + ex);
             }
             Thread.sleep(cycleFreq * 1000);
	  }
       }
       catch (InterruptedException ex) {
          logger.log(Level.SEVERE, "Operation:run:InterruptedException> " + ex.getMessage());
       }
       logger.finer("Operation:run> Stop thread Operation");
    }
}
