/*
 * This Class is used for GUI using Glg Toolkit
 */
import com.genlogic.*;
import java.util.*;

import java.net.URL;
import java.net.URI;
import java.net.MalformedURLException;

import java.util.logging.Logger;
import java.util.logging.Level;

import java.awt.Color;
import javax.swing.*;
import java.awt.event.*;
import java.awt.Frame;
import java.awt.Dimension;
import java.awt.Container;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import javax.swing.BoxLayout;
import java.awt.Insets;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import static javafx.concurrent.Worker.State.FAILED;
import javafx.embed.swing.JFXPanel;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebEvent;
import javafx.scene.web.WebView;
import javafx.concurrent.Worker.State;
import javafx.scene.Node;
import javafx.collections.*;
import javafx.collections.ListChangeListener.*;

import java.lang.Runtime;
import java.lang.System;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.SwingUtilities;

import com.gluonapplication.ViewData;
import com.gluonapplication.ViewGlobal;
import com.gluonapplication.ViewSafetyFlags;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;

public class GlgGui extends JFrame implements ChannelList, Runnable  {

    private static final long serialVersionUID = 354054054055L;
    private static final String PANEL_BACKGROUND = "#21304F";
    private static final String TITLE_BACKGROUND = "#0e1726";
    private static final String ACCENT_COLOR = "AQUA";
    private static final double SAFETY_CONTENT_MARGIN = 14.0;
    private DeviceManager deviceManager;
    public GlgGui parent;
    private String title;
    private Thread thread;
    private static final Logger logger = Logger.getLogger("Main");
    private Container content;
    private JPanel panel;
    private JFXPanel jfxPanel1;
    private JFXPanel jfxPanel2;
    private JFXPanel jfxPanel3;
    private WebEngine engine1;
    private JPanel panelweb = new JPanel();
    private JPanel panelvac = new JPanel();
    private GlgJLWBean glg_bean1;
    private GlgJLWBean glg_bean2;
    public Hashtable<String, GlgChildGui> subwindows;
    public boolean isSuspended = false;
    private long pageTime = 30000;
    private long lastTime = 0;
    private boolean isVimLoaded = true;
    // O2 variables
    private SimpleDateFormat formatter = new SimpleDateFormat("EEE, dd-MMM-yyyy HH:mm:ss");
    private boolean GeneralOKst = true;
    private boolean NiOKst = true;
    private boolean WiOKst = true;
    private boolean InjOKst = true;
    private boolean DetOKst = true;
    private boolean TankOKst = true;
    private boolean CleanOKst = true;
    private boolean NEGeneralOKst = true;
    private boolean NETuOKst = true;
    private boolean NECryoOKst = true;
    private boolean NEBaseOKst = true;
    private boolean NECleanOKst = true;
    private boolean WEGeneralOKst = true;
    private boolean WETuOKst = true;
    private boolean WECryoOKst = true;
    private boolean WEBaseOKst = true;
    private boolean WECleanOKst = true;
    private String GeneralStr = "";
    private String NiStr = "";
    private String WiStr = "";
    private String InjStr = "";
    private String DetStr = "";
    private String CleanStr = "";
    private String TankStr = "";
    private String NEGeneralStr = "";
    private String NETuStr = "";
    private String NECryoStr = "";
    private String NEBaseStr = "";
    private String NECleanStr = "";
    private String WEGeneralStr = "";
    private String WETuStr = "";
    private String WECryoStr = "";
    private String WEBaseStr = "";
    private String WECleanStr = "";
    
    private int sleepTime = 1000;

    public GlgGui (DeviceManager _deviceManager, String _title) {

       title = _title;
       deviceManager = _deviceManager;
       parent = this;
       // Creating the display
       SwingUtilities.invokeLater(new Runnable() {
          public void run() {
            createAndShowGui();
          }
       });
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

    private void createAndShowGui () {
       
       try {
          logger.finer("GlgGui:createAndShowGui> Start Main Gui");
          
          //BoxLayout box = new BoxLayout(panelweb,BoxLayout.X_AXIS);
          panelweb.setLayout(new GridBagLayout());
          JPanel panel  = new JPanel(new GridBagLayout());
          panel.setBackground(Color.darkGray);
          panelweb.setBackground(Color.darkGray);
          panelvac.setBackground(Color.darkGray);
          this.getContentPane().add(panel);
          this.setExtendedState(JFrame.MAXIMIZED_BOTH);
          this.setUndecorated(true);
          this.setVisible(true);
          // Attach Beans to Frame
          glg_bean1 = new GlgJLWBean();
          glg_bean1.SetDrawingFile(mainDrawing1);
          glg_bean2 = new GlgJLWBean();
          glg_bean2.SetDrawingFile(mainDrawing2);
          
          
          // Add DMS & VIM
          initWebComponents();
          
          // Add Vac supervisor
          initVacComponents();
          
          // Add component to a frame
          panel.add(wrapWithTitle(glg_bean1, "NE BUILDING PARTICLE MONITORING", 30), new GridBagConstraints(0, 1, 1, 1, 0.1, 0.5
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));
          panel.add(wrapWithTitle(glg_bean2, "O₂ SENSORS", 30), new GridBagConstraints(1, 1, 1, 1, 1.2, 1.0
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));
	  panel.add(jfxPanel3, new GridBagConstraints(2, 1, 1, 1, 1.0, 0.5
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));
          panel.add(panelweb, new GridBagConstraints(0, 0, 3, 1, 0.95, 0.95
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));	
	  			     
          
          glg_bean1.SetSTag("title", title, true);
          
          
          
          // Start thread
          this.doStart();
          
          // Init Time
          lastTime = System.currentTimeMillis();
       }
       catch (Exception ex) {
          logger.log(Level.SEVERE, "GlgGui:createAndShowGui> " + ex.getMessage());
       }
    }
    private void initWebComponents() {
        jfxPanel1 = new JFXPanel();
        jfxPanel2 = new JFXPanel();
        createWebScene();
        panelweb.add(jfxPanel1, new GridBagConstraints(0, 0, 1, 1, 1.0, 1.0
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));	
        panelweb.add(jfxPanel2, new GridBagConstraints(1, 0, 1, 1, 0.9, 1.0
						     , GridBagConstraints.CENTER, GridBagConstraints.BOTH,
						     new Insets(1, 1, 1, 1), 0, 0));	
    }
    
    private void initVacComponents() {
        jfxPanel3 = new JFXPanel();
        createVacScene();
      
    }
    private void createVacScene() {

        Platform.runLater(new Runnable() {
            @Override public void run() {
                ViewData global = new ViewGlobal("GLOBAL", "GLOBAL");
                global.isSuspended = false;
                new Thread(global).start();
                Scene sceneVac = new Scene(buildVacWrapped(global, "VACUUM MONITORING", 48.0));
                jfxPanel3.setScene(sceneVac);
                }
          });
    }

    // Mirrors work_cbsaspanel CbsaspanelFx.buildVacScene: external title bar on top,
    // top 48 px of the FXML cropped (it's empty space above the diagram), no
    // additional cyan border since GLOBAL.fxml already paints one at y=48.
    private BorderPane buildVacWrapped(Pane content, String title, double topCrop) {
        Label titleLabel = createPanelTitle(title);

        if (topCrop > 0) {
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
            clip.setX(0);
            clip.setY(topCrop);
            clip.widthProperty().bind(content.widthProperty());
            clip.heightProperty().bind(content.heightProperty().subtract(topCrop));
            content.setClip(clip);
            content.setTranslateY(-topCrop);
        }

        Group group = new Group(content);
        Scale scale = new Scale(1, 1, 0, 0);
        group.getTransforms().add(scale);

        StackPane contentPane = new StackPane(group);
        contentPane.setAlignment(Pos.TOP_LEFT);
        contentPane.setStyle("-fx-background-color: " + PANEL_BACKGROUND + ";");

        final double[] natural = {0, 0};
        Runnable updateScale = () -> {
            double naturalW = natural[0];
            double effectiveH = natural[1] - topCrop;
            double availW = contentPane.getWidth();
            double availH = contentPane.getHeight();
            if (naturalW > 0 && effectiveH > 0 && availW > 0 && availH > 0) {
                double s = Math.min(availW / naturalW, availH / effectiveH);
                scale.setX(s);
                scale.setY(s);
                group.setTranslateX(Math.max(0, (availW - naturalW * s) / 2));
                group.setTranslateY(Math.max(0, (availH - effectiveH * s) / 2));
            }
        };
        content.layoutBoundsProperty().addListener((obs, oldB, newB) -> {
            if (newB.getWidth() > 0 && newB.getHeight() > 0) {
                natural[0] = newB.getWidth();
                natural[1] = newB.getHeight();
                Platform.runLater(updateScale);
            }
        });
        Bounds initial = content.getLayoutBounds();
        if (initial.getWidth() > 0 && initial.getHeight() > 0) {
            natural[0] = initial.getWidth();
            natural[1] = initial.getHeight();
            Platform.runLater(updateScale);
        }
        contentPane.widthProperty().addListener((obs, oldW, newW) -> Platform.runLater(updateScale));
        contentPane.heightProperty().addListener((obs, oldH, newH) -> Platform.runLater(updateScale));

        BorderPane decorated = new BorderPane();
        decorated.setStyle("-fx-background-color: black;");
        decorated.setTop(titleLabel);
        decorated.setCenter(contentPane);
        return decorated;
    }
    private void createWebScene() {

        Platform.runLater(new Runnable() {
            @Override public void run() {
                WebView view1 = new WebView();
                engine1 = view1.getEngine();
               
                view1.setZoom(0.10);
                view1.setFontScale(7);
                
                // hide webview scrollbars whenever they appear.
                view1.getChildrenUnmodifiable().addListener(new ListChangeListener<Node>() {
                  @Override public void onChanged(Change<? extends Node> change) {
                                Set<Node> deadSeaScrolls = view1.lookupAll(".scroll-bar");
                                for (Node scroll : deadSeaScrolls) {
                                    scroll.setVisible(false);
                                }
                            }
                });

                watchLoad(engine1);
                jfxPanel1.setScene(new Scene(view1));

                // Safety NE + LEGEND scene (replaces former VIM webview)
                ViewData safetyFlagsNE = new ViewSafetyFlags("NESAFETYFLAGS", "SafetyFlagsNE");
                safetyFlagsNE.isSuspended = false;
                new Thread(safetyFlagsNE).start();

                StackPane safetyNEPane = createScaledNodePanel(safetyFlagsNE, "LASER BEAMS - NE", SAFETY_CONTENT_MARGIN);
                StackPane legendPane = createLegendPanel();

                HBox safetyRoot = new HBox(8, safetyNEPane, legendPane);
                safetyRoot.setStyle("-fx-background-color: black; -fx-padding: 8;");
                HBox.setHgrow(safetyNEPane, Priority.ALWAYS);
                HBox.setHgrow(legendPane, Priority.ALWAYS);
                safetyNEPane.prefWidthProperty().bind(safetyRoot.widthProperty().multiply(0.5));
                legendPane.prefWidthProperty().bind(safetyRoot.widthProperty().multiply(0.5));

                jfxPanel2.setScene(new Scene(safetyRoot));
            }
        });
    }

    // Swing wrapper that mirrors the FX createPanelTitle visual style so that
    // the GLG beans get the same cyan-on-slate header as the JavaFX panels.
    // contentTopCrop hides the GLG drawing's internal title bar by translating
    // the bean upward inside a clipping panel.
    private JComponent wrapWithTitle(final JComponent content, String titleText, final int contentTopCrop) {
       JLabel title = new JLabel(titleText, SwingConstants.CENTER);
       title.setOpaque(true);
       title.setBackground(new Color(0x0e, 0x17, 0x26));
       title.setForeground(Color.CYAN);
       title.setFont(new java.awt.Font("System", java.awt.Font.PLAIN, 24));
       title.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
       title.setPreferredSize(new java.awt.Dimension(0, 42));

       JComponent contentArea;
       if (contentTopCrop > 0) {
          final JPanel cropPanel = new JPanel(null);
          cropPanel.setOpaque(false);
          cropPanel.add(content);
          cropPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
             @Override
             public void componentResized(java.awt.event.ComponentEvent e) {
                content.setBounds(0, -contentTopCrop, cropPanel.getWidth(), cropPanel.getHeight() + contentTopCrop);
             }
          });
          contentArea = cropPanel;
       }
       else {
          JPanel pass = new JPanel(new java.awt.BorderLayout());
          pass.setOpaque(false);
          pass.add(content, java.awt.BorderLayout.CENTER);
          contentArea = pass;
       }

       JPanel contentWrapper = new JPanel(new java.awt.BorderLayout());
       contentWrapper.setBackground(new Color(0x21, 0x30, 0x4F));
       contentWrapper.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
       contentWrapper.add(contentArea, java.awt.BorderLayout.CENTER);

       JPanel wrapper = new JPanel(new java.awt.BorderLayout(0, 0));
       wrapper.setBackground(Color.black);
       wrapper.add(title, java.awt.BorderLayout.NORTH);
       wrapper.add(contentWrapper, java.awt.BorderLayout.CENTER);
       return wrapper;
    }

    private Label createPanelTitle(String text) {
       Label titleLabel = new Label(text);
       titleLabel.setMaxWidth(Double.MAX_VALUE);
       titleLabel.setPrefHeight(42);
       titleLabel.setAlignment(Pos.CENTER);
       titleLabel.setStyle("-fx-text-fill: " + ACCENT_COLOR + "; -fx-font-size: 24; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-color: " + TITLE_BACKGROUND + "; -fx-background-radius: 5;");
       return titleLabel;
    }

    private StackPane createLegendPanel() {
       try {
          FXMLLoader loader = new FXMLLoader(getClass().getResource("/SAFETYFLAGSLEGEND.fxml"));
          Pane legend = loader.load();
          return createScaledNodePanel(legend, "LEGEND", SAFETY_CONTENT_MARGIN);
       }
       catch (java.io.IOException ex) {
          logger.log(Level.SEVERE, "GlgGui:createLegendPanel> " + ex.getMessage());
          return createScaledNodePanel(new Pane(), "LEGEND", SAFETY_CONTENT_MARGIN);
       }
    }

    private StackPane createScaledNodePanel(Node content, String panelTitle, double contentMargin) {
       Label titleLabel = createPanelTitle(panelTitle);
       if (content instanceof javafx.scene.Parent) {
          ((javafx.scene.Parent) content).setStyle("-fx-background-color: " + PANEL_BACKGROUND + ";");
       }

       Group group = new Group(content);
       Scale scale = new Scale(1, 1, 0, 0);
       group.getTransforms().add(scale);

       StackPane contentPane = new StackPane(group);
       contentPane.setAlignment(Pos.TOP_LEFT);
       contentPane.setStyle("-fx-background-color: " + PANEL_BACKGROUND + "; -fx-border-color: " + ACCENT_COLOR + "; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");

       final double[] naturalSize = {0, 0};
       Runnable updateScale = () -> {
          double naturalWidth = naturalSize[0];
          double naturalHeight = naturalSize[1];
          double availableWidth = contentPane.getWidth() - 2 * contentMargin;
          double availableHeight = contentPane.getHeight() - 2 * contentMargin;
          if (naturalWidth > 0 && naturalHeight > 0 && availableWidth > 0 && availableHeight > 0) {
             double newScale = Math.min(availableWidth / naturalWidth, availableHeight / naturalHeight);
             scale.setX(newScale);
             scale.setY(newScale);
             group.setTranslateX(contentMargin + Math.max(0, (availableWidth - naturalWidth * newScale) / 2));
             group.setTranslateY(contentMargin + Math.max(0, (availableHeight - naturalHeight * newScale) / 2));
          }
       };
       content.layoutBoundsProperty().addListener((obs, oldB, newB) -> {
          if (newB.getWidth() > 0 && newB.getHeight() > 0) {
             naturalSize[0] = newB.getWidth();
             naturalSize[1] = newB.getHeight();
             Platform.runLater(updateScale);
          }
       });
       Bounds initialBounds = content.getLayoutBounds();
       if (initialBounds.getWidth() > 0 && initialBounds.getHeight() > 0) {
          naturalSize[0] = initialBounds.getWidth();
          naturalSize[1] = initialBounds.getHeight();
          Platform.runLater(updateScale);
       }
       contentPane.widthProperty().addListener((obs, oldW, newW) -> Platform.runLater(updateScale));
       contentPane.heightProperty().addListener((obs, oldH, newH) -> Platform.runLater(updateScale));

       BorderPane decorated = new BorderPane();
       decorated.setStyle("-fx-background-color: black;");
       decorated.setTop(titleLabel);
       decorated.setCenter(contentPane);

       StackPane panel = new StackPane(decorated);
       panel.setStyle("-fx-background-color: black;");
       return panel;
    }
    // A failed page load (network blip, server restart) is logged and retried
    // after 30 s. It used to raise a modal JOptionPane that stayed on the wall
    // display until somebody clicked OK.
    private void watchLoad(final WebEngine engine) {
        final javafx.animation.PauseTransition retry =
            new javafx.animation.PauseTransition(javafx.util.Duration.seconds(30));
        retry.setOnFinished(e -> {
            String url = engine.getLocation();
            if (url != null && !url.isEmpty()) engine.load(url);
        });
        engine.getLoadWorker().stateProperty().addListener(new ChangeListener<State>() {
            public void changed(ObservableValue<? extends State> o, State old, State state) {
                if (state == FAILED) {
                    Throwable ex = engine.getLoadWorker().getException();
                    logger.warning("GlgGui:watchLoad> Loading " + engine.getLocation() + " failed ("
                                   + (ex != null ? ex.getMessage() : "unknown error") + "), retry in 30 s");
                    retry.playFromStart();
                } else if (state == State.SUCCEEDED) {
                    retry.stop();
                }
            }
        });
    }
    public void loadURL1() {
        Platform.runLater(new Runnable() {
            @Override public void run() {
                engine1.load("https://dms.virgo-gw.eu/");
            }
        });
    }

    public void exitProgram() {

       /*logger.finer("GlgGui:createAndShowGui: Stopping devices threads...");
       for (Map.Entry<String, Device> d : deviceManager.deviceList.entrySet())
          (d.getValue()).doStop();
       logger.finer("GlgGui:createAndShowGui: Stopping child gui threads...");
       for (String key: subwindows.keySet())
          subwindows.get(key).doStop();
       logger.finer("GlgGui:createAndShowGui: Stopping main gui thread...");
       this.doStop();*/
       System.exit(0);
    }
    // Status values already reported as having no color mapping (logged once each)
    private final Set<String> unmappedColors = new HashSet<String>();

    // Set a color tag from a status->color table. A status value missing from
    // the table falls back to the "unknown" grey (entry 255) instead of passing
    // null to SetGTag, which throws a NullPointerException on every update cycle.
    private void setColorTag(String glgName, Hashtable<Integer,GlgPoint> colors, double value) {
       GlgPoint color = colors.get((int)value);
       if (color == null) {
          if (unmappedColors.add(glgName + "=" + (int)value))
             logger.warning("GlgGui:setColorTag> No color for glgName=" + glgName + " value=" + (int)value + ", using grey");
          color = colors.get(255);
          if (color == null) color = new GlgPoint(0.5,0.5,0.5);
       }
       glg_bean1.SetGTag(glgName, color, true);
    }

    public void updateGui() {
    
       //
       // Check first connection OK
       //
       Device dev1 = deviceManager.getDevice("SC");
       if ( dev1 != null ) {
          DataElement dcom = dev1.getDataElement("COMST");
          if ( dcom.value == 1 ) {
              glg_bean1.SetGTag( "titleCol", new GlgPoint(0.5,0.5,0.5), true ); // Title grey for no connection
          }
          else
              glg_bean1.SetGTag( "titleCol", new GlgPoint(0.,1.0,1.0), true ); // Title grey for no connection
             
       }
       // Update PANEL1 data
       for (Map.Entry<String, String> e : PANEL1STATUS.entrySet()) {
         String glgName =  e.getKey();
         String dataName = e.getValue();
         if ( dataName == null ) continue;
         // Get corresponding device from deviceManager
         String deviceName = dataName.split("_",2)[0];
         Device device = deviceManager.getDevice(deviceName);
         // Get corresponding data element from device
         if ( device != null ) {
            DataElement dataElement = device.getDataElement(dataName.split("_",2)[1]);
            if (dataElement == null) {
               logger.finer("GlgGui:updateGui> dataName= " + dataName + " glgName=" + glgName + " device name=" + deviceName + " does not EXIST!");
               continue;
            }
            try {
               logger.finer("GlgGui:updateGui> Treating  dataName= " + dataName + " glgName=" + glgName + " device name=" + deviceName + " dataElement.value=" + dataElement.value);
               String glgNameTmp = glgName.replace("Str", "");
               glgNameTmp = glgNameTmp.replace(deviceName,""); // Remove device name in glgNameTmp String
               if (!glgName.contains("sub")) {
                  if ( glgName.contains("Running")  )// Instrument Running flag
                     setColorTag(glgName, PCounterColorSTATUS, dataElement.value);
                  if ( glgName.contains("Error") )// Instrument Error flag
                     setColorTag(glgName, PCounterColorINSTRSTATUS, dataElement.value);
                  if ( glgName.contains("Com") )  // Instrument Com flag
                     setColorTag(glgName, PCounterColorCOMSTATUS, dataElement.value);
                  if ( glgName.contains("Status") )  // Instrument Channel flag
                     setColorTag(glgName, PCounterColorFLAGSTATUS, dataElement.value);
               }
               if ( glgName.contains("Val") && // Val is a tag for object value (double type) property
                   !glgName.contains("sub")) {  // sub is reserved for childGui only
                  glg_bean1.SetDTag(glgName, dataElement.value, true);
                  logger.finer("GlgGui:updateGui> UPDATE Val for glgName=" + glgName + " dataElement name=" + 
                    dataElement.name + " type=" + dataElement.type + " value=" + 
                    dataElement.value);
               }
            }
            catch (Exception ex) {
               ex.printStackTrace();
            }
          }
       } 
       // Update PANEL2 data
       /*
       GeneralOKst = true;
       NiOKst = true;
       WiOKst = true;
       InjOKst = true;
       DetOKst = true;
       TankOKst = true;
       CleanOKst = true;
       */
       NEGeneralOKst = true;
       NETuOKst = true;
       NECryoOKst = true;
       NEBaseOKst = true;
       NECleanOKst = true;
       /*
       WEGeneralOKst = true;
       WETuOKst = true;
       WECryoOKst = true;
       WEBaseOKst = true;
       WECleanOKst = true;
     
       GeneralStr = "";
       NiStr = "";
       WiStr = "";
       InjStr = "";
       DetStr = "";
       CleanStr = "";
       TankStr = "";
       */
       NEGeneralStr = "";
       NETuStr = "";
       NECryoStr = "";
       NEBaseStr = "";
       NECleanStr = "";
       /*
       WEGeneralStr = "";
       WETuStr = "";
       WECryoStr = "";
       WEBaseStr = "";
       WECleanStr = "";
       */
       //
       // Check first that connection is OK
       //
       Device dev = deviceManager.getDevice("SC2");
       if ( dev != null ) {
          DataElement dcom = dev.getDataElement("COMST");
          if ( dcom.value == 1 ) {
              glg_bean2.SetGTag( "NEGeneralCol", new GlgPoint(0.5,0.5,0.5), true ); // General color Alarm
      	      glg_bean2.SetGTag( "NEZoneFrameCol", new GlgPoint(0.5,0.5,0.5), true ); // General Frame color Alarm
              glg_bean2.SetGTag( "NETunnelZoneCol", new GlgPoint(0.5,0.5,0.5), true ); // Wi color Alarm
              glg_bean2.SetGTag( "NETunnelZoneFrameCol", new GlgPoint(0.5,0.5,0.5), true ); // Wi Frame color Alarm
              glg_bean2.SetGTag( "NEBaseZoneCol", new GlgPoint(0.5,0.5,0.5), true ); // Inj color Alarm
              glg_bean2.SetGTag( "NEBaseZoneFrameCol", new GlgPoint(0.5,0.5,0.5), true ); // Inj Frame color Alarm
              glg_bean2.SetGTag( "NECryoZoneCol", new GlgPoint(0.5,0.5,0.5), true ); // Det color Alarm
              glg_bean2.SetGTag( "NECryoZoneFrameCol", new GlgPoint(0.5,0.5,0.5), true ); // Det Frame color Alarm
              glg_bean2.SetGTag( "NECleanZoneCol", new GlgPoint(0.5,0.5,0.5), true ); // Clean color Alarm
              glg_bean2.SetGTag( "NECleanZoneFrameCol", new GlgPoint(0.5,0.5,0.5), true ); // Clean Frame color Alarm
              for (Map.Entry<String, String> e : PANEL2STATUS.entrySet()) {
         		   String glgName =  e.getKey();
                           try {
         			if ( glgName.contains("Col") && 
                                     (glgName.contains("ZONE") || 
                                      glgName.contains("LN2VALVE") ||
                                      glgName.contains("SIREN"))) {
		    			    glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(255), true ); 
                                            glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(255), true );
		    		   }
		    	   }
                           catch (Exception ex) {}
              }
              return;
          }
       }
       boolean AlrmSt = false;
       for (Map.Entry<String, String> e : PANEL2STATUS.entrySet()) {
         String glgName =  e.getKey();
         String dataName = e.getValue();
         if ( dataName == null ) continue;
         // Get corresponding device from deviceManager
         String deviceName = dataName.split("_",2)[0];
         Device device = deviceManager.getDevice(deviceName);
         
         // Get corresponding data element from device
         if ( device != null ) {
            DataElement dataElement = device.getDataElement(dataName.split("_",2)[1]);
            if (dataElement == null) {
               logger.finer("GlgGui:updateGui> dataName= " + dataName + " glgName=" + glgName + " device name=" + deviceName + " does not EXIST!");
               continue;
            }
            try {
               logger.finer("GlgGui:updateGui> Treating  dataName= " + dataName + " glgName=" + glgName + " device name=" + deviceName + " dataElement.value=" + dataElement.value);
               
               //
               // SENSORS O2 STATUS UPDATE
               //    
               /* 
               if ( glgName.contains("Col") && 
                    glgName.contains("ZONE") && 
		    !glgName.contains("SIREN") &&
		    !glgName.contains("VALVE")) { // Central building        
                     //System.out.println("Tag: " + glgName + " (Channel: " + glgName + ")");
                     int[] status = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// There are 16 status bits
		     for (int k = 0 ; k < 16 ; k++) status[k] = ((int)(dataElement.value) >> k) & 1;
	             if ( status[2] == 1 || status[3] == 1 || status[4] == 1 || status[11] == 1 || status[15] == 1 ) { // Alarm (1,2,3 levels), Alarm to be resetted - Report
			             
			 if ( status[2] == 1 || status[3] == 1 || status[4] == 1) {
			     GeneralOKst = false;
			     GeneralStr = "CENTRAL BUILDING: DO NOT ENTER/NON ENTRARE;CALL/CONTATTARE VACUUM ONCALL/CONTROL ROOM";
			 }
			 if (glgName.contains("ZONE_A")) { // Tank Zone
			     TankOKst = false;
			     TankStr = "WARNING Tank Zone";
			 }
			 if (glgName.contains("ZONE_B") || glgName.contains("ZONE_C")) { // WI Zone
			     WiOKst = false;
			     WiStr = "WARNING West Input Zone";
			 }
			 if (glgName.contains("ZONE_E") || glgName.contains("ZONE_D")) { // NI Zone
			     NiOKst = false;
			     NiStr = "WARNING North Input Zone";
			 }
			 if (glgName.contains("ZONE_F")) { // Detection Zone
			     DetOKst = false;
			     DetStr = "WARNING Detection Zone";
			 }
			 if (glgName.contains("ZONE_G")) { // Injection Zone
			     InjOKst = false;
			     InjStr = "WARNING Injection Zone";
			 }
			 if (glgName.contains("CLEAN")) { // Clean Room Zone
			     CleanOKst = false;
			     CleanStr = "WARNING Clean Room Zone";
			 }
		     }    
		     if ( status[7] == 1 ) {
                         if (!glgName.contains("PUSH")) {
                             glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(0), true ); // Normal Working
                             glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(0), true );
                         }
                         else 
                             glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(0), true ); // Normal Working
                     }
		     if ( status[2] == 1 ) {
                         AlrmSt = true;
                         if (!glgName.contains("PUSH")) {
                             glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(1), true ); // Alarm Level 1
                             glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(1), true );
                         }
                         else 
                             glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(1), true ); // Alarm Level 1
                     }
                     if ( status[3] == 1 ) {
                        AlrmSt = true;
                        if (!glgName.contains("PUSH")) {
                            glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(2), true ); // Alarm Level 2
                            glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(2), true );
                        }
                        else 
                            glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(2), true ); // Alarm Level 2
                     }
                     if ( status[4] == 1 ) {
                         AlrmSt = true;
                         if (!glgName.contains("PUSH")) {
                             glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(3), true ); // Alarm Level 3
                             glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(3), true );
                         }
                         else 
                             glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(3), true ); // Alarm Level 3
                     }
                     if ( status[0] == 1 ){
                          if (!glgName.contains("PUSH")) {
                              glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(5), true ); // Faulty
                              glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(5), true );
                          }
                          else 
                              glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(5), true ); // Faulty
                     }
                     if ( (status[11] == 1 || status[15] == 1  || status[10] == 1 || status[14] == 1) && AlrmSt == false){
                         if (!glgName.contains("PUSH")) {
                             glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                             glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(6), true );
                         }
                         else 
                             glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                     }
                     if ( status[8] == 1 ){
                         if (!glgName.contains("PUSH")) {
                             glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(4), true ); // Unset
                             glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(4), true );
                         }
                         else 
                             glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(4), true ); // Unset
                     }
               }  */     
               
               if ( glgName.contains("Col") && 
                   glgName.contains("NE_") && 
		   !glgName.contains("SIREN") &&
		   !glgName.contains("VALVE")) { // North End building        
                     //System.out.println("Tag: " + glgName + " (Channel: " + glgName + ")");
                   int[] status = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// There are 16 status bits
                   for (int k = 0 ; k < 16 ; k++) status[k] = ((int)(dataElement.value) >> k) & 1;
	           if ( status[2] == 1 || status[3] == 1 || status[4] == 1 || status[11] == 1 || status[15] == 1 ) { // Alarm (1,2,3 levels), Alarm to be resetted - Report
			             
	               if ( status[2] == 1 || status[3] == 1 || status[4] == 1) {
		           NEGeneralOKst = false;
			   NEGeneralStr = "DO NOT ENTER: CALL/CONTATTARE CONTROL ROOM / VAC";
		       }
		       if (glgName.contains("TOWER")) { // Cryotrap Zone
		           NECryoOKst = false;
			   NECryoStr = "WARNING Cryotrap Zone";
		       }
		       if (glgName.contains("TUNNEL")) { // Tunnel Zone
		           NETuOKst = false;
		           NETuStr = "WARNING Tunnel Zone";
		       }
		       if (glgName.contains("CLEAN")) { // Cleanroom Zone
		           NECleanOKst = false;
		           NECleanStr = "WARNING Cleanroom Zone";
		       }
	               if (glgName.contains("BASE")) { // Baseroom Zone
			   NEBaseOKst = false;
			   NEBaseStr = "WARNING Baseroom Zone";
		       }
	           }
		   if ( status[7] == 1 ) {
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(0), true ); // Normal Working
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(0), true );
                       }
                       else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(0), true ); // Normal Working
                   }
		   if ( status[2] == 1 ) {
                       AlrmSt = true;
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(1), true ); // Alarm Level 1
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(1), true );
                       }
                       else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(1), true ); // Alarm Level 1
                   }
                   if ( status[3] == 1 ) {
                       AlrmSt = true;
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(2), true ); // Alarm Level 2
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(2), true );
                       }
                       else  
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(2), true ); // Alarm Level 2
                   }
                   if ( status[4] == 1 ) {
                       AlrmSt = true;
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(3), true ); // Alarm Level 3
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(3), true );
                       }
                       else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(3), true ); // Alarm Level 3
                   }
                   if ( status[0] == 1 ) {
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(5), true ); // Faulty
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(5), true );
                       }
                       else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(5), true ); // Faulty
                   }
                   if ( (status[11] == 1 || status[15] == 1  || status[10] == 1 || status[14] == 1) && AlrmSt == false){
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(6), true );
                       }
                       else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                  }
                  if ( status[8] == 1 ) {
                       if (!glgName.contains("PUSH")) {
                           glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(4), true ); // Unset
                           glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(4), true );
                       }
                        else 
                           glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(4), true ); // Unset
                  }  
              }
              /*
               if ( glgName.contains("Col") && 
                    glgName.contains("WE_") && 
		    !glgName.contains("SIREN") &&
	            !glgName.contains("VALVE")) { // West End building        
                     
                   int[] status = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};// There are 16 status bits
		   for (int k = 0 ; k < 16 ; k++) status[k] = ((int)(dataElement.value) >> k) & 1;
		   if ( status[2] == 1 || status[3] == 1 || status[4] == 1 || status[11] == 1 || status[15] == 1 ) { // Alarm (1,2,3 levels), Alarm to be resetted - Report
		          
		       if ( status[2] == 1 || status[3] == 1 || status[4] == 1) {
			   WEGeneralOKst = false;
			   WEGeneralStr = "WEST END BUILDING: DO NOT ENTER/NON ENTRARE;CALL/CONTATTARE VACUUM ONCALL/CONTROL ROOM";
                       }
		       if (glgName.contains("TOWER")) { // Cryotrap Zone
			   WECryoOKst = false;
			   WECryoStr = "WARNING Cryotrap Zone";
	               }
		       if (glgName.contains("TUNNEL")) { // Tunnel Zone
			   WETuOKst = false;
			   WETuStr = "WARNING Tunnel Zone";
		       }
		       if (glgName.contains("CLEAN")) { // Cleanroom Zone
			   WECleanOKst = false;
			   WECleanStr = "WARNING Cleanroom Zone";
		       }
		       if (glgName.contains("BASE")) { // Baseroom Zone
			   WEBaseOKst = false;
			   WEBaseStr = "WARNING Baseroom Zone";
                       }
			         }
		       if ( status[7] == 1 ) {
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(0), true ); // Normal Working
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(0), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(0), true ); // Normal Working
                       }
		       if ( status[2] == 1 ) {
                           AlrmSt = true;
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(1), true ); // Alarm Level 1
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(1), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(1), true ); // Alarm Level 1
                       }
                       if ( status[3] == 1 ) {
                           AlrmSt = true;
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(2), true ); // Alarm Level 2
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(2), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(2), true ); // Alarm Level 2
                       }
                       if ( status[4] == 1 ) {
                           AlrmSt = true;
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(3), true ); // Alarm Level 3
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(3), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(3), true ); // Alarm Level 3
                       }
                       if ( status[0] == 1 ){
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(5), true ); // Faulty
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(5), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(5), true ); // Faulty
                       }
                       if ( (status[11] == 1 || status[15] == 1  || status[10] == 1 || status[14] == 1) && AlrmSt == false){
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(6), true );
                           }
                           else 
                              glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                       }
                       if ( status[8] == 1 ){
                           if (!glgName.contains("PUSH")) {
                               glg_bean2.SetGTag( glgName, SensorO2ColorSTATUS.get(4), true ); // Unset
                               glg_bean2.SetGTag( glgName+"Val", SensorO2ColorSTATUS.get(4), true );
                           }
                           else 
                               glg_bean2.SetGTag( glgName, PushO2ColorSTATUS.get(4), true ); // Unset
                       }
                   }   
                   */
                   //
                   // SIREN FOR ALL BUILDINGS
                   //  
                   if (glgName.contains("Col") && 
                       (glgName.contains("SIREN") || glgName.contains("LN2VALVE"))) { // CB,NE,WE buildings siren/ln2valve       
                       
                       int[] status = {0,0,0,0,0,0,0};// There are 7 status bits
		       for (int k = 0 ; k < 7 ; k++) status[k] = ((int)(dataElement.value) >> k) & 1;
                           if ( status[0] == 0 && status[2] == 0 && status[1] != 1 ) 
                               glg_bean2.SetGTag( glgName, RelayO2ColorSTATUS.get(0), true ); // Normal Working
			   else if ( status[0] == 1 || status[5] == 1  ) 
                               glg_bean2.SetGTag( glgName, RelayO2ColorSTATUS.get(3), true ); // Alarm
                           else if ( status[3] == 1 ) 
                               glg_bean2.SetGTag( glgName, RelayO2ColorSTATUS.get(5), true ); // Faulty
                           else if ( status[6] == 1 || status[4] == 1 ) 
                               glg_bean2.SetGTag( glgName, RelayO2ColorSTATUS.get(6), true ); // Alarm/Fault to be resetted
                           else if ( status[2] == 1 ) 
                               glg_bean2.SetGTag( glgName, RelayO2ColorSTATUS.get(4), true ); // Unset
		   }
		   //
                   // Update Visibility 
                   //
                   if ( !glgName.contains("Val") &&
		        !glgName.contains("Col") && 
		        !glgName.equals("")) 
                       glg_bean2.SetDResource( glgName+"/Visibility", 1. ); 
                   //
                   // Update Val
                   //
                   if ( glgName.contains("Val"))
                       glg_bean2.SetDResource( glgName +"/Value", dataElement.value, true );
                   //
                   //  Update time
                   //
                   glg_bean2.SetSTag( "TimeStr",formatter.format(new Date()), true);  
                   
                   //
		   // Update strings
		   //
                   updateStrings();
                       
               }
               catch (Exception ex) {
                   ex.printStackTrace();
               }
          }
       } 
    }
    public void updateStrings() {
    //
    // Update strings
    //
    //System.out.println("UPDATE STRINGS");
    // GeneralText
    /*
    if (GeneralOKst == false) {
      glg_bean2.SetSTag( "GeneralStr", GeneralStr, true ); // General alarm
      glg_bean2.SetGTag( "GeneralCol", new GlgPoint(1.,0.,0.), true ); // General color Alarm
      glg_bean2.SetGTag( "CBZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // General Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "GeneralStr", "CENTRAL BUILDING O2 SENSOR MONITORING : OK" , true ); // General OK
      glg_bean2.SetGTag( "GeneralCol", new GlgPoint(0.,1.,1.), true ); // General color OK
      glg_bean2.SetGTag( "CBZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // General Frame color Alarm
    }*/
    
    if (NEGeneralOKst == false) {
      glg_bean2.SetSTag( "NEGeneralStr", NEGeneralStr, true ); // NE General alarm
      glg_bean2.SetGTag( "NEGeneralCol", new GlgPoint(1.,0.,0.), true ); // NE General color Alarm
      glg_bean2.SetGTag( "NEZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // NE Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NEGeneralStr", "NE BUILDING O2 SENSOR MONITORING : OK" , true ); // NE General OK
      glg_bean2.SetGTag( "NEGeneralCol", new GlgPoint(0.,1.,1.), true ); // NE General color OK
      glg_bean2.SetGTag( "NEZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // NE Frame color Alarm
    }
    /*
    if (WEGeneralOKst == false) {
      glg_bean2.SetSTag( "WEGeneralStr", WEGeneralStr, true ); // WE General alarm
      glg_bean2.SetGTag( "WEGeneralCol", new GlgPoint(1.,0.,0.), true ); // WE General color Alarm
      glg_bean2.SetGTag( "WEZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // WE Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WEGeneralStr", "WEST END BUILDING O2 SENSOR MONITORING : OK" , true ); // WE General OK
      glg_bean2.SetGTag( "WEGeneralCol", new GlgPoint(0.,1.,1.), true ); // WE General color OK
      glg_bean2.SetGTag( "WEZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // WE Frame color Alarm
    }
    */
    // Status Zone in Central building
    /*
    if (TankOKst == false) {
      glg_bean2.SetSTag( "TankZoneStr", TankStr, true ); // Tank Alarm
      glg_bean2.SetGTag( "TankZoneCol", new GlgPoint(1.,0.,0.), true ); // Tank color Alarm
      glg_bean2.SetGTag( "TankZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Tank Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "TankZoneStr", "Tank Zone OK", true ); // Tank OK
      glg_bean2.SetGTag( "TankZoneCol", new GlgPoint(0.,1.,1.), true ); // Tank color OK
      glg_bean2.SetGTag( "TankZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Tank Frame color OK
    }
    if (WiOKst == false) {
      glg_bean2.SetSTag( "WiZoneStr", WiStr, true ); // Wi Alarm
      glg_bean2.SetGTag( "WiZoneCol", new GlgPoint(1.,0.,0.), true ); // Wi color Alarm
      glg_bean2.SetGTag( "WiZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Wi Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WiZoneStr", "West Input Zone OK", true ); // Wi OK
      glg_bean2.SetGTag( "WiZoneCol", new GlgPoint(0.,1.,1.), true ); // Wi color OK
      glg_bean2.SetGTag( "WiZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Wi Frame color OK
    }
    if (NiOKst == false) {
      glg_bean2.SetSTag( "NiZoneStr", NiStr, true ); // Ni Alarm
      glg_bean2.SetGTag( "NiZoneCol", new GlgPoint(1.,0.,0.), true ); // Ni color Alarm
      glg_bean2.SetGTag( "NiZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Ni Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NiZoneStr", "North Input Zone OK", true ); // Ni OK
      glg_bean2.SetGTag( "NiZoneCol", new GlgPoint(0.,1.,1.), true ); // Ni color OK
      glg_bean2.SetGTag( "NiZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Ni Frame color OK
    }
    if (DetOKst == false) {
      glg_bean2.SetSTag( "DetZoneStr", DetStr, true ); // Detection Alarm
      glg_bean2.SetGTag( "DetZoneCol", new GlgPoint(1.,0.,0.), true ); // Detection color Alarm
      glg_bean2.SetGTag( "DetZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Detection Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "DetZoneStr", "Detection Zone OK", true ); // Detection OK
      glg_bean2.SetGTag( "DetZoneCol", new GlgPoint(0.,1.,1.), true ); // Detection color OK
      glg_bean2.SetGTag( "DetZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Detection Frame color OK
    }
    if (InjOKst == false) {
      glg_bean2.SetSTag( "InjZoneStr", InjStr, true ); // Inj Alarm
      glg_bean2.SetGTag( "InjZoneCol", new GlgPoint(1.,0.,0.), true ); // Inj color Alarm
      glg_bean2.SetGTag( "InjZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Inj Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "InjZoneStr", "Injection Zone OK", true ); // Inj OK
      glg_bean2.SetGTag( "InjZoneCol", new GlgPoint(0.,1.,1.), true ); // Inj color OK
      glg_bean2.SetGTag( "InjZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Inj Frame color OK
    }
    if (CleanOKst == false) {
      glg_bean2.SetSTag( "CleanZoneStr", CleanStr, true ); // Clean Alarm
      glg_bean2.SetGTag( "CleanZoneCol", new GlgPoint(1.,0.,0.), true ); // Clean color Alarm
      glg_bean2.SetGTag( "CleanZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // Clean Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "CleanZoneStr", "Clean Room Zone OK", true ); // Clean OK
      glg_bean2.SetGTag( "CleanZoneCol", new GlgPoint(0.,1.,1.), true ); // Clean color OK
      glg_bean2.SetGTag( "CleanZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // Clean Frame color OK
    }*/
    // Status Zone in North End building
    
    if (NETuOKst == false) {
      glg_bean2.SetSTag( "NETunnelZoneStr", NETuStr, true ); // NE Tunnel Alarm
      glg_bean2.SetGTag( "NETunnelZoneCol", new GlgPoint(1.,0.,0.), true ); // NE Tunnel color Alarm
      glg_bean2.SetGTag( "NETunnelZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // NE Tunnel Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NETunnelZoneStr", "Tunnel Zone OK", true ); // NE Tunnel OK
      glg_bean2.SetGTag( "NETunnelZoneCol", new GlgPoint(0.,1.,1.), true ); // NE Tunnel color OK
      glg_bean2.SetGTag( "NETunnelZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // NE Tunnel color OK
    }
    if (NECryoOKst == false) {
      glg_bean2.SetSTag( "NECryoZoneStr", NECryoStr, true ); // NE Cryo Alarm
      glg_bean2.SetGTag( "NECryoZoneCol", new GlgPoint(1.,0.,0.), true ); // NE Cryo color Alarm
      glg_bean2.SetGTag( "NECryoZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // NE Cryo Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NECryoZoneStr", "Cryotrap Zone OK", true ); // NE Cryo OK
      glg_bean2.SetGTag( "NECryoZoneCol", new GlgPoint(0.,1.,1.), true ); // NE Cryo color OK
      glg_bean2.SetGTag( "NECryoZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // NE Cryo Frame color OK
    }
    if (NECleanOKst == false) {
      glg_bean2.SetSTag( "NECleanZoneStr", NECleanStr, true ); // NE Cleanroom Alarm
      glg_bean2.SetGTag( "NECleanZoneCol", new GlgPoint(1.,0.,0.), true ); // NE Cleanroom color Alarm
      glg_bean2.SetGTag( "NECleanZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // NE Cleanroom Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NECleanZoneStr", "Cleanroom Zone OK", true ); // NE Cleanroom OK
      glg_bean2.SetGTag( "NECleanZoneCol", new GlgPoint(0.,1.,1.), true ); // NE Cleanroom color OK
      glg_bean2.SetGTag( "NECleanZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // NE Cleanroom Frame color OK
    }
    if (NEBaseOKst == false) {
      glg_bean2.SetSTag( "NEBaseZoneStr", NEBaseStr, true ); // NE Baseroom Alarm
      glg_bean2.SetGTag( "NEBaseZoneCol", new GlgPoint(1.,0.,0.), true ); // NE Baseroom color Alarm
      glg_bean2.SetGTag( "NEBaseZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // NE Baseroom Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "NEBaseZoneStr", "Baseroom Zone OK", true ); // NE Baseroom OK
      glg_bean2.SetGTag( "NEBaseZoneCol", new GlgPoint(0.,1.,1.), true ); // NE Baseroom color OK
      glg_bean2.SetGTag( "NEBaseZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // NE Baseroom Frame color OK
    }
    /*
    // Status Zone in West End building
    if (WETuOKst == false) {
      glg_bean2.SetSTag( "WETunnelZoneStr", WETuStr, true ); // WE Tunnel Alarm
      glg_bean2.SetGTag( "WETunnelZoneCol", new GlgPoint(1.,0.,0.), true ); // WE Tunnel color Alarm
      glg_bean2.SetGTag( "WETunnelZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // WE Tunnel Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WETunnelZoneStr", "Tunnel Zone OK", true ); // WE Tunnel OK
      glg_bean2.SetGTag( "WETunnelZoneCol", new GlgPoint(0.,1.,1.), true ); // WE Tunnel color OK
      glg_bean2.SetGTag( "WETunnelZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // WE Tunnel color OK
    }
    if (WECryoOKst == false) {
      glg_bean2.SetSTag( "WECryoZoneStr", WECryoStr, true ); // WE Cryo Alarm
      glg_bean2.SetGTag( "WECryoZoneCol", new GlgPoint(1.,0.,0.), true ); // WE Cryo color Alarm
      glg_bean2.SetGTag( "WECryoZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // WE Cryo Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WECryoZoneStr", "Cryotrap Zone OK", true ); // WE Cryo OK
      glg_bean2.SetGTag( "WECryoZoneCol", new GlgPoint(0.,1.,1.), true ); // WE Cryo color OK
      glg_bean2.SetGTag( "WECryoZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // WE Cryo Frame color OK
    }
    if (WECleanOKst == false) {
      glg_bean2.SetSTag( "WECleanZoneStr", WECleanStr, true ); // WE Cleanroom Alarm
      glg_bean2.SetGTag( "WECleanZoneCol", new GlgPoint(1.,0.,0.), true ); // WE Cleanroom color Alarm
      glg_bean2.SetGTag( "WECleanZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // WE Cleanroom Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WECleanZoneStr", "Cleanroom Zone OK", true ); // WE Cleanroom OK
      glg_bean2.SetGTag( "WECleanZoneCol", new GlgPoint(0.,1.,1.), true ); // WE Cleanroom color OK
      glg_bean2.SetGTag( "WECleanZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // WE Cleanroom Frame color OK
    }
    if (WEBaseOKst == false) {
      glg_bean2.SetSTag( "WEBaseZoneStr", WEBaseStr, true ); // WE Baseroom Alarm
      glg_bean2.SetGTag( "WEBaseZoneCol", new GlgPoint(1.,0.,0.), true ); // WE Baseroom color Alarm
      glg_bean2.SetGTag( "WEBaseZoneFrameCol", new GlgPoint(1.,0.,0.), true ); // WE Baseroom Frame color Alarm
    }
    else {
      glg_bean2.SetSTag( "WEBaseZoneStr", "Baseroom Zone OK", true ); // WE Baseroom OK
      glg_bean2.SetGTag( "WEBaseZoneCol", new GlgPoint(0.,1.,1.), true ); // WE Baseroom color OK
      glg_bean2.SetGTag( "WEBaseZoneFrameCol", new GlgPoint(0.,1.,1.), true ); // WE Baseroom Frame color OK
    }
    */
   }
    public void run () {
       
       try {
          loadURL1();
          while (true) {
	     // Get rid of GlgLogic popup window
	     Frame[] frames = Frame.getFrames();
             for (Frame frame : frames) {
                if (frame.getClass().getCanonicalName().contains("JFrame")) { 
                   frame.setVisible(false); 
                   frame.dispose();
                }
             }
             if (isSuspended == false) {
                // Update Glg Gui tags
                updateGui();	
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                   public void run() {
                      // Update Bean
                      glg_bean1.validate();
                      glg_bean1.repaint();
                      // Update Bean
                      glg_bean2.validate();
                      glg_bean2.repaint();
                   
                      /*if ( System.currentTimeMillis() > pageTime + lastTime) {
                         lastTime = System.currentTimeMillis();
                         // Load web page
                         if (isVimLoaded == true) {
                            loadURL("https://dms.virgo-gw.eu/");
                            isVimLoaded = false;
                         }
                         else {
                            loadURL("https://vim.virgo-gw.eu/");
                            isVimLoaded = true;
                         }
                      }*/
                      
                   }
                });
             }
             Thread.sleep(sleepTime);
	  }
       }
       catch (InterruptedException ex) {
          logger.log(Level.SEVERE, "GlgGui:run:InterruptedException> " + ex.getMessage());
       }
       catch (NullPointerException ex) {
          logger.log(Level.SEVERE, "GlgGui:run:NullPointerException> " + ex.getMessage());
       }
       catch (Exception ex) {
          logger.log(Level.SEVERE, "GlgGui:run:Exception> " + ex.getMessage());
       }    
       logger.finer("GlgGui:run> Exiting Main Gui");
    }    
}
