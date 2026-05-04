package net.minecraft.crazyentity;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class C840001 {
   private static final int EMPTY = Integer.MIN_VALUE;
   private static final int DELETED = Integer.MAX_VALUE;
   private int[] keys;
   private Object[] values;
   private int size;
   private int mask;

   public C840001(int capacity) {
      int n;
      for(n = 1; n < capacity; n <<= 1) {
      }

      this.keys = new int[n];
      this.values = new Object[n];
      this.mask = n - 1;
      Arrays.fill(this.keys, Integer.MIN_VALUE);
   }

   public C840001() {
      this(16);
   }

   private int hash(int k) {
      return k * -1640531527 & this.mask;
   }

   public int size() {
      return this.size;
   }

   public void put(int key, Object value) {
      if ((double)this.size >= (double)this.keys.length * 0.7) {
         this.resize(this.keys.length * 2);
      }

      int pos = this.hash(key);
      int start = pos;
      int firstDeleted = -1;

      do {
         int k = this.keys[pos];
         if (k == Integer.MIN_VALUE) {
            int insertPos = firstDeleted != -1 ? firstDeleted : pos;
            this.keys[insertPos] = key;
            this.values[insertPos] = value;
            ++this.size;
            return;
         }

         if (k == Integer.MAX_VALUE) {
            if (firstDeleted == -1) {
               firstDeleted = pos;
            }
         } else if (k == key) {
            this.values[pos] = value;
            return;
         }

         pos = pos + 1 & this.mask;
      } while(pos != start);

      this.resize(this.keys.length * 2);
      this.put(key, value);
   }

   public Object get(int key) {
      int pos = this.hash(key);
      int start = pos;
      int loop = 0;

      do {
         int k = this.keys[pos];
         if (k == Integer.MIN_VALUE) {
            return null;
         }

         if (k == key) {
            return this.values[pos];
         }

         pos = pos + 1 & this.mask;
      } while(pos != start);

      return null;
   }

   public void clear() {
      Arrays.fill(this.keys, Integer.MIN_VALUE);
      Arrays.fill(this.values, (Object)null);
      this.size = 0;
   }

   private void resize(int newCapacity) {
      int[] oldKeys = this.keys;
      Object[] oldValues = this.values;
      this.keys = new int[newCapacity];
      this.values = new Object[newCapacity];
      Arrays.fill(this.keys, Integer.MIN_VALUE);
      this.mask = newCapacity - 1;
      this.size = 0;

      for(int i = 0; i < oldKeys.length; ++i) {
         int k = oldKeys[i];
         if (k != Integer.MIN_VALUE && k != Integer.MAX_VALUE) {
            this.put(k, oldValues[i]);
         }
      }

   }

   public void remove(int key) {
      int pos = this.hash(key);
      int loop = 0;
      int start = pos;

      do {
         int k = this.keys[pos];
         if (k == Integer.MIN_VALUE) {
            return;
         }

         if (k == key) {
            this.keys[pos] = Integer.MAX_VALUE;
            this.values[pos] = null;
            --this.size;
            if ((double)this.size < (double)this.keys.length * (double)0.25F) {
               this.resize(this.keys.length);
            }

            return;
         }

         pos = pos + 1 & this.mask;
      } while(pos != start);

   }

   public Iterable entries() {
      return () -> new Iterator() {
            int pos = 0;
            int nextIndex = -1;

            public boolean hasNext() {
               if (this.nextIndex != -1) {
                  return true;
               } else {
                  while(this.pos < C840001.this.keys.length) {
                     int k = C840001.this.keys[this.pos];
                     Object v = C840001.this.values[this.pos];
                     if (k != Integer.MIN_VALUE && k != Integer.MAX_VALUE && v != null) {
                        this.nextIndex = this.pos;
                        return true;
                     }

                     ++this.pos;
                  }

                  return false;
               }
            }

            public Entry next() {
               if (!this.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  int i = this.nextIndex;
                  this.nextIndex = -1;
                  this.pos = i + 1;
                  return new Entry(C840001.this.keys[i], C840001.this.values[i]);
               }
            }
         };
   }

   public static class Entry {
      public final int key;
      public final Object value;

      public Entry(int key, Object value) {
         this.key = key;
         this.value = value;
      }
   }
}

