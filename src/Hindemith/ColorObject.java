/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Hindemith;

/**
 *
 * @author witzg
 */
public class ColorObject {
      Integer color;
      Double  length;
      Double x_pos;
      Integer y_pos;
      Boolean new_voice_flag = false;
      
      public Integer get_color() {
          return color;
      }
      
      public Boolean get_voice_flag() {
          return new_voice_flag;
      }
      
      public Double get_length () {
          return length;
      }
      
      public Double get_x_pos() {
          return x_pos;
      }
      
      public Integer get_y_pos() {
          return y_pos;
      }
}
