/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package canonizer;
 

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.midi.InvalidMidiDataException;
import org.jfugue.Player;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Soundbank;
import javax.sound.midi.Synthesizer;
import Hindemith.ColorObject;
import Hindemith.Color_listener;
import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;

/**
 *
 * @author witzg
 */

public class PlayDisplay {

    public static class PlayDisplayThread extends JFrame implements Runnable {

        private Thread tperm;
        boolean exit = false;
        private static Player b_player = new Player();
        Random gen = new Random();
        JPanel panel;
        Integer h_dim;
        Integer v_dim;
        static boolean built_panel;
        
        public PlayDisplayThread(){
            super("SVG Viewer");
            this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            this.setUndecorated(true);
//            panel.setLayout(new BorderLayout());
//            this.setContentPane(panel);
            //this.pack();
            this.setLocationRelativeTo(null);
            this.setExtendedState(JFrame.MAXIMIZED_BOTH);
            h_dim = this.getWidth();
            //v_dim = this.getHeight();
            v_dim = 150;
            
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
            File directory = new File("/home/piadmin/musicbox/queue/");
            File punt_dir = new File("/home/piadmin/musicbox/punt/");
            if (System.getProperty("os.name").contains("Windows")) {
                directory = new File(".\\queue\\");
                punt_dir = new File(".\\punt\\");
            }
            int tcount = 1;
            Color_listener listener = new Color_listener();
            listener.set_ydim(v_dim);
            int pcount = 1;
            


            while(!exit) {
            try {
                create_player();
                } catch (InvalidMidiDataException | IOException
                        | MidiUnavailableException | OutOfMemoryError ex) {
                    Logger.getLogger(
                     PlayDisplay.class.getName()).log(Level.SEVERE, null, ex);
                    System.out.println("ERROR - NO MIDI AVAILABLE");

                }
                Boolean played = false;
                Boolean punted = false;

                try {
                    System.out.println("looking for old file in queue");
                    File midif = find_oldest(directory);
                    if (midif == null) {
                        System.out.println("Queue Empty - Punting");
                        midif = new File(punt_dir.getAbsolutePath() 
                            + "/punt" + pcount + ".mid");
                        punted = true;
                        if (pcount == 9) pcount = 0;
                        else pcount++;
                    }
                    
                    System.out.println("FILE NAME " + midif.getName());
                    org.jfugue.Pattern midi_data = b_player.loadMidi(midif);
                    System.out.println(midi_data);
                    ArrayList<ColorObject> color_lines = listener.listen(midi_data);
                    built_panel = false;
                    panel = new JPanel() {
                        
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            //this.setBackground(back);
                            this.setBackground(Color.black);
                            System.out.println("running paintcomponent");
                            System.out.println("color_lines size: " + color_lines.size());
                            Integer r_seed = gen.nextInt(255);
                            Integer g_seed = gen.nextInt(255);
                            Integer b_seed = gen.nextInt(255);
                            Integer stored = 0;

                            //for (ColorObject note_color : color_lines) {
                            for (int ix = 0; ix < color_lines.size(); ix++)    {
                                ColorObject note_color = color_lines.get(ix);
                                Integer note_length = note_color.get_length().intValue();
                                if (note_length == 0) note_length =300;
                                System.out.print("color " +note_color.get_color()
                                                + " length " + note_color.get_length().intValue()
                                                + " x " + note_color.get_x_pos().intValue()
                                                + " y " + note_color.get_y_pos()
                                                 );
                                System.out.println();
                                Integer c_val = (note_color.get_color());
                                if (c_val < 255)
                                    c_val = Math.abs((c_val + ((c_val - stored)*10))%256);
                                stored = c_val;
                                //System.out.println("cval: " + c_val);
//                                g.setColor(new Color (c_val, c_val, 
//                                                      c_val));
//                                g.setColor(new Color (gen.nextInt(255), 
//                                                      gen.nextInt(255), 
//                                                      gen.nextInt(255)));
                                g.setColor(new Color ((r_seed+c_val)%256,
                                                      Math.abs(g_seed- c_val)%256,
                                                      b_seed));
                                g.fillRect(note_color.get_x_pos().intValue(), 
                                        note_color.get_y_pos(),
                                    note_length,
                                    v_dim);

                                           
                            }
                            System.out.println("finished painting component");
                            built_panel = true;
                        }                            
                    };
                    System.out.println("adding panel");
                    add(panel);
                    setVisible(true);
                    System.out.println("done adding panel");
                    b_player.playMidiDirectly(midif);    
                    if (!punted) played = true;
                    color_lines.clear();
                    System.out.println("removing panel");
                    remove(panel);

                } catch (IOException|NullPointerException ex) {
                    Logger.getLogger(PlayDisplay.class.getName()).log(Level.SEVERE, null, ex);
                    try {
                        File punt = new File(punt_dir.getAbsolutePath() 
                            + "/punt" + pcount + ".mid");
                        b_player.playMidiDirectly(punt);
                        if (pcount == 9) pcount = 0;
                        else pcount++;
                    } catch (IOException | InvalidMidiDataException ex1) {
                        Logger.getLogger(PlayDisplay.class.getName()).log(Level.SEVERE, null, ex1);
                    }
                } catch (InvalidMidiDataException ex) {
                    Logger.getLogger(PlayDisplay.class.getName()).log(Level.SEVERE,
                                 null, ex);
                    played = true;
                    }
                if (played) remove_oldest(directory);
                tcount++;
                //this.pack();
                
                //setVisible(false);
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
                if (f.length() == 0) {
                    f.delete();
                    continue;
                }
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
                    MidiUnavailableException, OutOfMemoryError {
            Random roll = new Random();
            Synthesizer synth;
            Soundbank soundbank;
            String dir_string = "/home/piadmin/musicbox/soundfonts/";
            if (System.getProperty("os.name").contains("Windows")) {
                dir_string = 
                    "C:\\Users\\witzg\\OneDrive\\Documents\\Soundfonts\\color_canon\\";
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
