package net.minecraft.crazyentity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.ClassInstanceMultiMap;

public class C840003 extends ClassInstanceMultiMap {
   private final Map byClass = new HashMap();
   private final Class baseClass;
   private final List allInstances = new ArrayList();
   private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

   public C840003(Class baseClass) {
      super(baseClass);
      this.baseClass = baseClass;
      this.byClass.put(baseClass, this.allInstances);
   }

   public boolean add(Object obj) {
      this.lock.writeLock().lock();

      boolean var8;
      try {
         boolean added = false;

         for(Map.Entry e : this.byClass.entrySet()) {
            if (((Class)e.getKey()).isInstance(obj)) {
               added |= ((List)e.getValue()).add(obj);
            }
         }

         var8 = added;
      } finally {
         this.lock.writeLock().unlock();
      }

      return var8;
   }

   public boolean remove(Object obj) {
      this.lock.writeLock().lock();

      boolean var8;
      try {
         boolean removed = false;

         for(Map.Entry e : this.byClass.entrySet()) {
            if (((Class)e.getKey()).isInstance(obj)) {
               removed |= ((List)e.getValue()).remove(obj);
            }
         }

         var8 = removed;
      } finally {
         this.lock.writeLock().unlock();
      }

      return var8;
   }

   public boolean contains(Object obj) {
      this.lock.readLock().lock();

      boolean var2;
      try {
         var2 = this.find(obj.getClass()).contains(obj);
      } finally {
         this.lock.readLock().unlock();
      }

      return var2;
   }

   public Collection find(Class clazz) {
      this.lock.writeLock().lock();

      Collection var3;
      try {
         if (!this.baseClass.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException("Don't know how to search for " + String.valueOf(clazz));
         }

         List<? extends T> list = (List)this.byClass.computeIfAbsent(clazz, (c) -> {
            Stream var10000 = this.allInstances.stream();
            Objects.requireNonNull(c);
            return (List)var10000.filter(c::isInstance).collect(Collectors.toList());
         });
         var3 = Collections.unmodifiableCollection(list);
      } finally {
         this.lock.writeLock().unlock();
      }

      return var3;
   }

   public Iterator iterator() {
      this.lock.readLock().lock();

      Iterator var1;
      try {
         var1 = (new ArrayList(this.allInstances)).iterator();
      } finally {
         this.lock.readLock().unlock();
      }

      return var1;
   }

   public List getAllInstances() {
      this.lock.readLock().lock();

      List var1;
      try {
         var1 = List.copyOf(this.allInstances);
      } finally {
         this.lock.readLock().unlock();
      }

      return var1;
   }

   public int size() {
      this.lock.readLock().lock();

      int var1;
      try {
         var1 = this.allInstances.size();
      } finally {
         this.lock.readLock().unlock();
      }

      return var1;
   }

   public void clear() {
      this.lock.writeLock().lock();

      try {
         this.allInstances.clear();
         this.byClass.clear();
         this.byClass.put(this.baseClass, this.allInstances);
      } finally {
         this.lock.writeLock().unlock();
      }

   }
}

