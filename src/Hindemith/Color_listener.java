/*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package Hindemith;

import org.jfugue.*;
import java.util.ArrayList;
/**
* Marks accents in a jfugue music string produced by a Rhythm module
* Accents are evaluated slightly in hindsight or retrograde since a note 
* can only been analyzed for accented-ness once it has ended, ie when the 
* parser detects another note. Most notes are added to the output with their
* accented status in limbo. The exception is the first accented note of the pattern
* which is added to the output with its accented status turned on. 
* 
* The output is an array of "melodic notes" which differ from Jfugue notes in that they
* have an accent value and also record the time elapsed up until that point.
* @author J.Witzgall Trick's Music Boxes
 */
public class Color_listener implements ParserListener{
    Double duration_tally = 0.00; //time as a division of a whole note up to this point
    //Double previous_duration = 0.00; Not used
    ArrayList<ColorObject> color_lines = new ArrayList();
    Double x_cursor = 0.0;
    Integer y_cursor = 0;
    Integer x_dim = 100;
    Integer y_dim;
    Boolean new_voice = false;
    Integer vmult = 0;
    String voice_string = "blank";
    MusicStringParser parser = new MusicStringParser();//uses the jfugue parser
    int ticker = 0; //Ticker measures ticks within an eighth note here 0 or 1
    int pending_note_index = -1; //Index of the note that is still "open"
    int pattern_index =0; //Index of this note in the pattern
    Double pending_duration = 0.00; //Duration total of the current open note
    Double prior_duration = 0.00;//Duration of the note prior to the pending
    boolean syncopate = false; //A flag to determine if a beat is held over
    int prior_index = 0; //Index in melodic_note_array of the prior to pending note
    
    /**
     * Listens to a generated rhythm pattern and outputs Melodic Notes with 
     * unassigned pitches
     * @param p a pattern
     * @return an ArrayList of Melodic Notes
     */
    public ArrayList<ColorObject> listen(Pattern p) {
        color_lines.clear();
        parser.addParserListener(this);
        try {
            parser.parse(p);
        } catch (JFugueException e)
        {
            e.printStackTrace();
        }
        return color_lines;
    }

    public void set_ydim(Integer y) {
        y_dim = y;
    }
    
    
    public void voiceEvent(Voice voice){
        //System.out.println("voice " + voice.getMusicString());
        if(!voice_string.equals(voice.getMusicString())) {
            new_voice = true;
            //System.out.println("setting new_Voice true");
            voice_string = voice.getMusicString();
        }
        
        if(voice.getMusicString().substring(1).equals("0")) vmult = 0;
        if(voice.getMusicString().substring(1).equals("1")) vmult = 1;
        if(voice.getMusicString().substring(1).equals("2")) vmult = 2;
        if(voice.getMusicString().substring(1).equals("3")) vmult = 3;
        if(voice.getMusicString().substring(1).equals("4")) vmult = 4;
        if(voice.getMusicString().substring(1).equals("5")) vmult = 5;
        if(voice.getMusicString().substring(1).equals("6")) vmult = 6;
        if(voice.getMusicString().substring(1).equals("7")) vmult = 7;
        if(voice.getMusicString().substring(1).equals("8")) vmult = 8;
	}

    public void instrumentEvent(Instrument instrument){
	}

    


    
    public void measureEvent(Measure measure){
	}
    
    
    public void timeEvent(Time time){
	}
    
    /**
     * Upon detecting a note, run getAccent on that note.
     * @param note 
     */
    
    @Override
    public void noteEvent(Note note){
	ColorObject note_color = new ColorObject();
        Byte transfer_b = note.getValue();
        note_color.color = transfer_b.intValue();
        if (note.getMusicString().contains("d0")){
            note_color.color = 255;
            note_color.length = 0.0; //0.03125
            return;
        }
        y_cursor = y_dim*vmult;
        if (new_voice) {
            x_cursor = 0.0;
            new_voice = false;
        }
        note_color.length = (note.getDecimalDuration()*100);
        note_color.x_pos = x_cursor;
        note_color.y_pos = y_cursor;
        x_cursor = x_cursor + note_color.length;
        color_lines.add(note_color);
    }

    
    public void sequentialNoteEvent(Note note){
	}

    
    public void parallelNoteEvent(Note note){
	}
    


    @Override
    public void layerEvent(Layer layer) {
    }

    @Override
    public void keySignatureEvent(KeySignature ks) {
     }

    @Override
    public void controllerEvent(Controller cntrlr) {
    }

    @Override
    public void channelPressureEvent(ChannelPressure cp) {
    }

    @Override
    public void polyphonicPressureEvent(PolyphonicPressure pp) {
    }

    @Override
    public void pitchBendEvent(PitchBend pb) {
    }

    @Override
    public void tempoEvent(Tempo tempo) {
    }

}
