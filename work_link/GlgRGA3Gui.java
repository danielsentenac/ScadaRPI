/*
 * This Class is used for RGA GUI using Glg Toolkit
 */

import com.genlogic.*;
import java.util.*;

import java.awt.event.*;

import java.util.logging.Logger;
import java.util.logging.Level;

import javax.swing.JFrame;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import java.text.SimpleDateFormat;

public class GlgRGA3Gui extends GlgChildGui {

    private static final long serialVersionUID = 364054054075L;
    private static final Logger logger = Logger.getLogger("Main");
    private int amuMax;
    private RgaHidenHal201RC rga;
    private JLabel statusBar;
    private static final long NO_DATA_ALARM_MS = 30000;
    private static final Color OK_BG = new Color(30, 60, 30);
    private static final Color ALARM_BG = new Color(150, 20, 20);
    private static final Color IDLE_BG = new Color(50, 50, 50);
    
    public GlgRGA3Gui (GlgGui _parent, DeviceManager _deviceManager, String _title, String _origin) {
       super(_parent, _deviceManager, _title, _origin);
       
    }

    protected void createAndShowGui () {
       
       try {
          // Attach Bean to Frame
          glg_bean = new GlgJLWBean();
          // Get RGA amuMax paramenter         
          RgaHidenHal201RC hal201rc = (RgaHidenHal201RC) deviceManager.getDevice("RGA" + origin);
          amuMax = hal201rc.amuMax;
          rga = hal201rc;
          logger.fine("GlgRGA3Gui::createAndShowGui> loading drawing RGA" + amuMax + ".g");
          glg_bean.SetDrawingFile("RGA" + amuMax + ".g");
          // Add glg_bean component to a frame
          // Drawing in the center, RGA diagnostic status bar at the bottom
          content.setLayout(new BorderLayout());
	  content.add( glg_bean, BorderLayout.CENTER );
          statusBar = new JLabel(" ");
          statusBar.setOpaque(true);
          statusBar.setBackground(IDLE_BG);
          statusBar.setForeground(Color.WHITE);
          statusBar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
          statusBar.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
          content.add( statusBar, BorderLayout.SOUTH );
          glg_bean.AddListener( GlgObject.INPUT_CB, new InputListener() );
          glg_bean.SetSTag("title", origin, true);

          // Create STATUS map origin dependent feature
          createStatusMap(STATUS);
       
          // Create CMD map origin dependent feature
          createCommandMap(CMD);
       } 
      catch (Exception e) {
          logger.log(Level.SEVERE, e.getMessage());
          e.printStackTrace();
      }
    }

    protected void createStatusMap(Hashtable < String, String > STATUS) {

       // RGA Gui case
       STATUS.clear();
       STATUS.put("RGAoperation", LINKSTATUS.get(origin + "operationsub"));
       STATUS.put("RGAoperationCol", LINKSTATUS.get(origin + "operationsub"));
       STATUS.put("RGAoperationStr", LINKSTATUS.get(origin + "operationsub"));
       STATUS.put("RGAdegas", LINKSTATUS.get(origin + "degassub"));
       STATUS.put("RGAdegasCol", LINKSTATUS.get(origin + "degassub"));
       STATUS.put("RGAdegasStr", LINKSTATUS.get(origin + "degassub"));
       STATUS.put("RGArunning", LINKSTATUS.get(origin + "runningsub"));
       STATUS.put("RGArunningCol", LINKSTATUS.get(origin + "runningsub"));
       STATUS.put("RGArunningStr", LINKSTATUS.get(origin + "runningsub"));
       STATUS.put("RGAmode", LINKSTATUS.get(origin + "modesub"));
       STATUS.put("RGAmodeCol", LINKSTATUS.get(origin + "modesub"));
       STATUS.put("RGAmodeStr", LINKSTATUS.get(origin + "modesub"));
       STATUS.put("FilamentStatus", LINKSTATUS.get(origin + "filamentsub"));
       STATUS.put("FilamentStatusCol", LINKSTATUS.get(origin + "filamentsub"));
       STATUS.put("FilamentStatusStr", LINKSTATUS.get(origin + "filamentsub"));
       STATUS.put("ElectronEnergy", LINKSTATUS.get(origin + "electronenergysub"));
       STATUS.put("ElectronEnergyCol", LINKSTATUS.get(origin + "electronenergysub"));
       STATUS.put("ElectronEnergyStr", LINKSTATUS.get(origin + "electronenergysub"));
       STATUS.put("Emission", LINKSTATUS.get(origin + "emissionsub"));
       STATUS.put("EmissionCol", LINKSTATUS.get(origin + "emissionsub"));
       STATUS.put("EmissionStr", LINKSTATUS.get(origin + "emissionsub"));
       STATUS.put("Multiplier", LINKSTATUS.get(origin + "multipliersub"));
       STATUS.put("MultiplierCol", LINKSTATUS.get(origin + "multipliersub"));
       STATUS.put("MultiplierStr", LINKSTATUS.get(origin + "multipliersub"));
       STATUS.put("Focus", LINKSTATUS.get(origin + "focussub"));
       STATUS.put("FocusCol", LINKSTATUS.get(origin + "focussub"));
       STATUS.put("FocusStr", LINKSTATUS.get(origin + "focussub"));
       STATUS.put("Cage", LINKSTATUS.get(origin + "cagesub"));
       STATUS.put("CageCol", LINKSTATUS.get(origin + "cagesub"));
       STATUS.put("CageStr", LINKSTATUS.get(origin + "cagesub"));

       String channelName =  STATUS.get("RGAoperation");
       // Get corresponding device from deviceManager
       String deviceName = channelName.split("_",2)[0];
       logger.finer("ORIGIN = " + origin);
       for ( int j = 0 ; j < amuMax ; j++) {// RGA data (plot)
          int index = j + 1;
          glg_bean.SetSResource("/RGA/DataGroup/DataSample" + j + "/TooltipLabel", 
                                "Mass:" + Integer.toString(index) ); // Set tooltip label
          if (index < 10 ) 
             STATUS.put("/RGA/DataGroup/DataSample" + j + "/Value", deviceName + "_" + "00" + index);
          else if ( index >= 10 && index < 100 ) 
             STATUS.put("/RGA/DataGroup/DataSample" + j + "/Value", deviceName + "_" + "0" + index);
          else
             STATUS.put("/RGA/DataGroup/DataSample" + j + "/Value", deviceName + "_"  + index);          
       }
    }

    protected void updateGui() {
       super.updateGui();
       updateStatusBar();
    }

    // Diagnostic line: says in words what the controller really does
    private void updateStatusBar() {
       if ( rga == null || statusBar == null ) return;
       long now = System.currentTimeMillis();
       int op = (int) rga.getDataElement("OPERATION").value;
       int running = (int) rga.getDataElement("RUNNING").value;
       int fil = (int) rga.getDataElement("FILAMENT").value;
       double emis = rga.getDataElement("EMISSION").value;
       int com = (int) rga.getDataElement("COMST").value;
       String state = rga.diagScanState;
       boolean scanRunning = state.startsWith("Run");
       String stateTxt = state.isEmpty() ? "idle" : state.replace(":", "");

       // First part: what is going on, in words
       String what;
       Color bg = IDLE_BG;
       if ( com != 0 ) {
          what = "NO COMMUNICATION with the RGA controller";
          bg = ALARM_BG;
       }
       else if ( running == 1 ) {
          long started = rga.diagScanStart;
          String since = started > 0 ? " for " + age(now - started) : "";
          if ( rga.diagScanStateTime > started + 5000 && !scanRunning ) {
             what = "RGA REFUSES TO SCAN: scan asked" + since + ", controller stays " + stateTxt
                    + (rga.diagPoints == 0 ? ", no mass data received" : "");
             bg = ALARM_BG;
          }
          else if ( rga.diagLastDataTime == 0 && started > 0 && now - started > NO_DATA_ALARM_MS ) {
             what = "NO MASS DATA: scan asked" + since + ", controller " + stateTxt;
             bg = ALARM_BG;
          }
          else if ( rga.diagLastDataTime > 0 && now - rga.diagLastDataTime > NO_DATA_ALARM_MS ) {
             what = "DATA STOPPED: last mass values " + age(now - rga.diagLastDataTime) + " ago, controller " + stateTxt;
             bg = ALARM_BG;
          }
          else {
             what = "Scanning"
                    + (rga.diagLastDataTime > 0 ? ": last data " + age(now - rga.diagLastDataTime) + " ago" : ": waiting for first data");
             bg = OK_BG;
          }
       }
       else
          what = "Scan stopped";

       StringBuilder line = new StringBuilder(what);
       line.append("  |  ").append(op == 1 ? "Operation" : "Standby");
       line.append("  |  Filament ").append(fil == 0 ? "none" : "F" + fil);
       line.append("  |  Emission set ").append((int) emis).append(" uA");
       if ( !rga.diagLastError.isEmpty() && now - rga.diagLastErrorTime < 3600000 )
          line.append("  |  Last error ").append(age(now - rga.diagLastErrorTime)).append(" ago: ")
              .append(rga.diagLastError);
       final String text = line.toString();
       final Color color = bg;
       SwingUtilities.invokeLater(new Runnable() {
          public void run() {
             statusBar.setText(text);
             statusBar.setToolTipText(text);
             statusBar.setBackground(color);
          }
       });
    }

    private static String age(long ms) {
       long s = ms / 1000;
       if ( s < 60 ) return s + " s";
       if ( s < 3600 ) return (s / 60) + " min " + (s % 60) + " s";
       return (s / 3600) + " h " + ((s % 3600) / 60) + " min";
    }

    public void updateGuiFeatures(String glgName, DataElement dataElement) {

        // RGA Gui case
        logger.finer("GlgRGAGui:updateGuiFeatures> UPDATE " + dataElement.name + "(" + glgName + ") with value=" 
                      + dataElement.value);
        if ( glgName.contains("operationCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, RGAONOFFColorSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("operationStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  RGAOperationONOFFSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("runningCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, RGAONOFFColorSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("runningStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  RGARunningONOFFSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("degasCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, RGAONOFFColorSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("degasStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  RGADegasONOFFSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("modeCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, RGAONOFFColorSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("modeStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  RGAMODESTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("FilamentStatusCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, RGAFilamentColorSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("FilamentStatusStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  RGAFilamentSTATUS.get((int)dataElement.value), true);
        }
        if ( glgName.contains("ElectronEnergyCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, new GlgPoint(0.6,0.6,0.6), true);
        }
        if ( glgName.contains("ElectronEnergyStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  "Electron Energy : " + Double.toString(dataElement.value) + " V", true);
        }
        if ( glgName.contains("EmissionCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, new GlgPoint(0.6,0.6,0.6), true);
        }
        if ( glgName.contains("EmissionStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  "Emission Current : " + Double.toString(dataElement.value) + " uA", true);
        }
        if ( glgName.contains("MultiplierCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, new GlgPoint(0.6,0.6,0.6), true);
        }
        if ( glgName.contains("MultiplierStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  "Multiplier Voltage : " + Double.toString(dataElement.value) + " V", true);
        }
        if ( glgName.contains("FocusCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, new GlgPoint(0.6,0.6,0.6), true);
        }
        if ( glgName.contains("FocusStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  "Focus Voltage : " + Double.toString(dataElement.value) + " V", true);
        }
        if ( glgName.contains("CageCol") ) {  // Col is a tag for object status (short type) color property
            glg_bean.SetGTag(glgName, new GlgPoint(0.6,0.6,0.6), true);
        }
        if ( glgName.contains("CageStr") ) { // Str is a tag for object status (short type) string property
            glg_bean.SetSTag(glgName,  "Cage Voltage : " + Double.toString(dataElement.value) + " V", true);
        }
        if ( glgName.contains("DataSample") ) { // DataSample is a tag for plot object value (double type) property
           if ( dataElement.value > 0 ) { // Log plot RGA
              logger.finer("UPDATE " + glgName + " dataName " + dataElement.name + " value " + dataElement.value);
              glg_bean.SetDResource(glgName, Math.log10(dataElement.value), true);
              glg_bean.SetDResource(glgName.replace("Value","TooltipValue"),dataElement.value);// Set tooltip value
           }
           else {
              logger.finer("UPDATE " + glgName + " dataName " + dataElement.name + " value " + dataElement.value);
              glg_bean.SetDResource(glgName, Math.log10(0), true);
           }
        }  
    }
  
    public class InputListener implements GlgInputListener { 

	public void InputCallback( GlgObject viewport, GlgObject message_obj )  {

           String origintag, format, action, subaction;
           origintag = message_obj.GetSResource( "Origin" );
	   format = message_obj.GetSResource( "Format" );
	   action = message_obj.GetSResource( "Action" );
	   subaction = message_obj.GetSResource( "SubAction" );
           logger.finer("Origin=" + origintag + " Format=" + format + " Action=" + action + " subAction=" + subaction);
           
           // Clicked on MAIN button
           if ((action.equals("MouseClick") || action.equals("Activate")) && origintag.equals("GLOBAL")) {
                parent.setExtendedState(JFrame.MAXIMIZED_BOTH);
                parent.toFront();
                parent.isSuspended = false;
                child.isSuspended = true;
            }
           // RGA Emission ON/OFF command
           else if ((action.equals("MouseClick") ) && origintag.equals("RGAoperationON") ) {
              String cmdName =  CMD.get(origin + "operation");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 1;
                 device.commandSetQueue.add(dataElement); // Set ON internal data command trigger
              }
           }
           else if ((action.equals("MouseClick") ) && origintag.equals("RGAoperationOFF")) {
              String cmdName =  CMD.get(origin + "operation");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 2;
                 device.commandSetQueue.add(dataElement); // Set OFF internal data command trigger
              }
           }
           // RGA Running ON/OFF command
           else if ((action.equals("MouseClick") ) && origintag.equals("RGArunningON") ) {
              String cmdName =  CMD.get(origin + "running");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 1;
                 device.commandSetQueue.add(dataElement); // Set ON internal data command trigger
              }
           }
           else if ((action.equals("MouseClick") ) && origintag.equals("RGArunningOFF")) {
              String cmdName =  CMD.get(origin + "running");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 2;
                 device.commandSetQueue.add(dataElement); // Set OFF internal data command trigger
              }
           }
           // RGA Degas ON/OFF command
           else if ((action.equals("MouseClick") ) && origintag.equals("RGAdegasON") ) {
              String cmdName =  CMD.get(origin + "degas");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 1;
                 device.commandSetQueue.add(dataElement); // Set ON internal data command trigger
              }
           }
           else if ((action.equals("MouseClick") ) && origintag.equals("RGAdegasOFF")) {
              String cmdName =  CMD.get(origin + "degas");
              if ( cmdName == null ) return; 
              // Get corresponding device from deviceManager
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              // Update dataElement
              if ( device != null ) {
                 DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
                 dataElement.setvalue = 2;
                 device.commandSetQueue.add(dataElement); // Set OFF internal data command trigger
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("Filament") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                if (origintag.contains("Filament") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Filament (1 OR 2)", true);

              }
           }
           else if (action.equals("MouseClick") && origintag.contains("mode") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("RGAmode") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Mode (0=Faraday, 1=SEM)", true);
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("ElectronEnergy") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("ElectronEnergy") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Electron Energy (4 -> 150 V)", true);
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("Multiplier") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("Multiplier") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Multiplier (0 -> 2000 V)", true);
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("Emission") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("Emission") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Emission Current (20 -> 5000 uA)", true);
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("Focus") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("Focus") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Focus (-200 -> 0 V)", true);
              }
           }
           else if (action.equals("MouseClick") && origintag.contains("Cage") ) { // SetPoint fields
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + origin + "," + origintag );
              String cmdName =  STATUS.get(origintag);
              logger.fine("GlgRgaGui::InputListener> Open Dialog command for " + cmdName );
              String deviceName = cmdName.split("_",2)[0];
              Device device = deviceManager.getDevice(deviceName);
              DataElement dataElement = device.getDataElement(cmdName.split("_",2)[1]);
              if (dataElement != null) {
                 if (origintag.contains("Cage") )
                    new DialogSetPoint(parent, origintag, device, dataElement, "Cage (-10 -> 10 V)", true);
              }
           }
        }
    }
}
