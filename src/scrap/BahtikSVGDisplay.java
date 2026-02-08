/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package scrap;
 

import org.apache.batik.swing.JSVGCanvas;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.midi.InvalidMidiDataException;
import org.jfugue.Player;
import java.util.Timer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;

/**
 *
 * @author witzg
 */

public class BahtikSVGDisplay {
    public static class bahtikPerm extends JFrame implements Runnable {

        private Thread tperm;
        private final JSVGCanvas canvas = new JSVGCanvas();
        boolean exit = false;
        private static Player b_player = new Player();
        Random generator = new Random();
        String sf_dir_string = "/home/piadmin/musicbox/drawings/";
        JPanel panel = new JPanel();
        
        public bahtikPerm(){
            super("SVG Viewer");
            if (System.getProperty("os.name").contains("Windows"))
                sf_dir_string = ".\\drawings\\";
//            File sf_dir = new File(sf_dir_string);
//            String[] sflist= sf_dir.list();
            //for(String s : sflist) System.out.println(s);
            this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            this.setUndecorated(true);
//            this.setUndecorated(true);
            panel.setLayout(new BorderLayout());
            panel.add("Center", canvas);
            this.setContentPane(panel);
            this.pack();
            //this.setBounds(150,150, this.getWidth(), this.getHeight());
            this.setLocationRelativeTo(null);
            this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        
        public void start (){
           System.out.println("Starting permutations " );
           if (tperm == null) {
              tperm = new Thread (this);
              tperm.setPriority(9);
              tperm.start ();
           }
        }
        
        /**
         *
         */
        @Override
        public  void run() {
            Timer myTimer = new Timer();
            File directory = new File("/home/piadmin/musicbox/queue/");
            File punt_dir = new File("/home/piadmin/musicbox/punt/");
            if (System.getProperty("os.name").contains("Windows")) {
                directory = new File(".\\queue\\");
                punt_dir = new File(".\\punt\\");
            }
            int tempo = 120;
            int tcount = 1;
            while(!exit) {
                int count = 1;
//                File sf_dir = new File(sf_dir_string);
//                String[] sflist= sf_dir.list();
//                Integer file_index = generator.nextInt(sflist.length);
//                String file_path = sf_dir_string + sflist[file_index];
//                System.out.println("file Path" + file_path);
//                File f = new File(file_path);

                System.out.println("looking for old file in queue");
                File midif = find_oldest(directory);

                System.out.println("FILE NAME " + midif.getName());
                Pattern tempo_letters = Pattern.compile("(^\\d+)");
                Matcher tempo_matcher = 
                        tempo_letters.matcher(midif.getName());
                boolean matchFound = tempo_matcher.find();
                if (matchFound) {
                    tempo = Integer.parseInt(tempo_matcher.group(1));
                    System.out.println("TEMPO MATCH " + tempo);
                }
                
                Boolean played = false;
                if (tcount > 2 ) {
                    try {
                        writeStringToFile(new SVGstringRandom().SVGstringMake(tempo));
                    } catch (FileNotFoundException ex) {
                        Logger.getLogger(BahtikSVGDisplay.class.getName()).log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        Logger.getLogger(BahtikSVGDisplay.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    File f = new File("animate");
                    System.out.println(f.getName());
                    canvas.loadSVGDocument(f.toURI().toString());
                    this.setVisible(true);                    
                }

                try {
                    create_player();
                } catch (InvalidMidiDataException | IOException | MidiUnavailableException ex) {
                    Logger.getLogger(BahtikSVGDisplay.class.getName()).log(Level.SEVERE, null, ex);
                }
                
                
                
                try {
                    b_player.playMidiDirectly(midif);
                    org.jfugue.Pattern midi_data = b_player.loadMidi(midif);
                    Integer number_of_notes = midi_data.getTokens().length;
                    played = true;
                } catch (IOException ex) {
                    Logger.getLogger(BahtikSVGDisplay.class.getName()).log(Level.SEVERE, null, ex);
                    try {
                        File punt = new File(punt_dir.getAbsolutePath() 
                            + "punt" + count + ".mid");
                        b_player.playMidiDirectly(punt);
                        count++;
                    } catch (IOException | InvalidMidiDataException ex1) {
                        Logger.getLogger(BahtikSVGDisplay.class.getName()).log(Level.SEVERE, null, ex1);
                    }
                } catch (InvalidMidiDataException ex) {
                    Logger.getLogger(
                        BahtikSVGDisplay.class.getName()).log(Level.SEVERE,
                                 null, ex);
                }

                
                
//                myDisplay.setVisible(false);
//                myDisplay.dispose();
                if (played) remove_oldest(directory);
//                b_player.close();
                //canvas.list();
                canvas.removeAll();
                tcount++;
            }
            
        }
     
        public void stop() {
            exit = true;
        }
        
        public File find_oldest(File queueDir){
            File[] musicFiles = queueDir.listFiles();
            long oldestDate = Long.MAX_VALUE;
            File oldestFile = null;
            System.out.println("LISTING FILES IN QUEUE");
            for(File f: musicFiles){
                System.out.println(f.getName() + " " + f.lastModified());
                if(f.lastModified() < oldestDate && f.getName().endsWith("mid")){
                    oldestDate = f.lastModified();
                    oldestFile = f;
                }               
            }
            if (oldestFile!= null)
                System.out.println("Playing " + oldestFile.getName());
            return oldestFile;
        }        

        public void remove_oldest(File queueDir){
            File[] musicFiles = queueDir.listFiles();
            long oldestDate = Long.MAX_VALUE;
            File oldestFile = null;
            for(File f: musicFiles){
                if(f.lastModified() < oldestDate && f.getName().endsWith("mid")){
                    oldestDate = f.lastModified();
                    oldestFile = f;
                }
            
            }
            //System.out.println("removing " + oldestFile.getName());
            if (null != oldestFile) oldestFile.delete();
        }  
        
        public void set_player(Player input_player) {
            b_player = input_player;
        }
        
        public void create_player() 
                throws InvalidMidiDataException, IOException, 
                    MidiUnavailableException {
            Random roll = new Random();
            Synthesizer synth;
            Soundbank soundbank;
            String dir_string = "/home/piadmin/musicbox/soundfonts/";
            if (System.getProperty("os.name").contains("Windows")) {
                dir_string = 
                    "C:\\Users\\witzg\\OneDrive\\Documents\\canon_soundfonts\\";
            }
            File sf_dir = new File(dir_string);
            String[] sflist= sf_dir.list();
            System.out.println("Getting Synth");
            synth = MidiSystem.getSynthesizer();
            System.out.println("Opening Synth");
            synth.open();
            soundbank = synth.getDefaultSoundbank();
            Integer file_index = roll.nextInt(sflist.length);
            String file_path = dir_string + sflist[file_index];
            System.out.println(file_path);
            File sbfile = new File(file_path);
            synth.unloadAllInstruments(soundbank);
            soundbank = MidiSystem.getSoundbank(sbfile);
            Boolean did_it_load = synth.loadAllInstruments(soundbank);
            System.out.println("did it load: " + did_it_load);
            Sequencer myseq = Player.getSequencerConnectedToSynthesizer(synth);
            System.out.println(myseq.getDeviceInfo());
            b_player = new Player(myseq);
        }
        
        public final void writeStringToFile(String str) throws IOException {
            try (BufferedWriter writer = 
                    new BufferedWriter(new FileWriter("animate"))) {
                writer.write(str);
            }
        }
    }
   
}
