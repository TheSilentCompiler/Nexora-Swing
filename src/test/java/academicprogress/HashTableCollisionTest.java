package academicprogress;

/** Tests linked-list collision resolution rather than only easy unique buckets. */
public final class HashTableCollisionTest {
    public static void run(){
        CourseHashTable hash=new CourseHashTable();
        String first=null,second=null;
        for(int i=0;i<200 && first==null;i++)for(int j=i+1;j<200;j++){
            String a="C"+i,b="C"+j;
            if(((a.hashCode()&0x7fffffff)%31)==((b.hashCode()&0x7fffffff)%31)) {first=a;second=b;break;}
        }
        if(first==null)throw new AssertionError("Collision pair not found");
        Course a=new Course(first,3,81),b=new Course(second,4,94);
        hash.put(first,a);hash.put(second,b);
        if(hash.get(first)!=a||hash.get(second)!=b||hash.collisionChainLength(first)<2)
            throw new AssertionError("Hash-table collision resolution failed");
        System.out.println("PASS Custom Hash Table separate chaining / collision");
    }
}
