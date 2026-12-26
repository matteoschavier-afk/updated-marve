package dev.marve.visuals.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Lrc {
   private Lrc() {
   }

   public static List<Lrc.Line> parse(String lrc) {
      List<Lrc.Line> out = new ArrayList<>();
      if (lrc == null) {
         return out;
      } else {
         for (String raw : lrc.split("\\R")) {
            String s = raw.trim();
            List<Long> times = new ArrayList<>();

            while (s.startsWith("[")) {
               int e = s.indexOf(93);
               if (e < 0) {
                  break;
               }

               String tag = s.substring(1, e);
               int c = tag.indexOf(58);

               try {
                  if (c > 0) {
                     times.add((long)((Integer.parseInt(tag.substring(0, c)) * 60 + Double.parseDouble(tag.substring(c + 1))) * 1000.0));
                  }
               } catch (NumberFormatException var12) {
               }

               s = s.substring(e + 1).trim();
            }

            for (long t : times) {
               out.add(new Lrc.Line(t, s));
            }
         }

         out.sort(Comparator.comparingLong(Lrc.Line::ms));
         return out;
      }
   }

   public static int indexAt(List<Lrc.Line> ls, long pos) {
      int lo = 0;
      int hi = ls.size() - 1;
      int r = -1;

      while (lo <= hi) {
         int mid = lo + hi >>> 1;
         if (ls.get(mid).ms() <= pos) {
            r = mid;
            lo = mid + 1;
         } else {
            hi = mid - 1;
         }
      }

      return r;
   }

   public record Line(long ms, String text) {
   }
}
