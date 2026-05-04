package net.minecraft.crazyentity;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Iterator;

public class C840002 extends AbstractInt2ObjectMap {
   private final C840001 core = new C840001();

   public Object put(int key, Object value) {
      this.core.put(key, value);
      return value;
   }

   public Object get(int key) {
      return this.core.get(key);
   }

   public Object remove(int key) {
      V val = (V)this.core.get(key);
      this.core.remove(key);
      return val;
   }

   public int size() {
      return this.core.size();
   }

   public void clear() {
      this.core.clear();
   }

   public ObjectSet int2ObjectEntrySet() {
      return new AbstractObjectSet() {
         public ObjectIterator iterator() {
            final Iterator<C840001.Entry<V>> it = C840002.this.core.entries().iterator();
            return new ObjectIterator() {
               public boolean hasNext() {
                  return it.hasNext();
               }

               public Int2ObjectMap.Entry next() {
                  C840001.Entry<V> e = (C840001.Entry)it.next();
                  return new AbstractInt2ObjectMap.BasicEntry(e.key, e.value);
               }
            };
         }

         public int size() {
            return C840002.this.core.size();
         }
      };
   }
}

