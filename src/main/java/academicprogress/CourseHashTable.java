package academicprogress;

/** New required DSA: custom hash table with separate chaining; never Java HashMap. */
public class CourseHashTable {
    private static final int BUCKETS=31;
    private static class Entry { String key; Course value; Entry next; Entry(String k,Course v,Entry n){key=k;value=v;next=n;} }
    private final Entry[] buckets=new Entry[BUCKETS];
    private static String key(String k) { return k.trim().toUpperCase(java.util.Locale.ROOT).replace(" ",""); }
    private static int index(String k) { return (key(k).hashCode()&0x7fffffff)%BUCKETS; }
    public void put(String code,Course course) {
        String k=key(code); int i=index(k);
        for(Entry e=buckets[i];e!=null;e=e.next) if(e.key.equals(k)){e.value=course;return;}
        buckets[i]=new Entry(k,course,buckets[i]);
    }
    public Course get(String code) { String k=key(code);for(Entry e=buckets[index(k)];e!=null;e=e.next)if(e.key.equals(k))return e.value;return null; }
    public boolean contains(String code){return get(code)!=null;}
    public int collisionChainLength(String code){int n=0;for(Entry e=buckets[index(code)];e!=null;e=e.next)n++;return n;}
}
