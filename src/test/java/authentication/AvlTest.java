package authentication;
public final class AvlTest {
    public static void run() {
        AuthAVLTree tree=new AuthAVLTree();
        for(int id:new int[]{30,10,20,40,50,45,5,12})tree.importUser(id,"student"+id+"@example.com","hash");
        if(!tree.containsUserId(45) || !tree.containsUserId(5) || tree.containsUserId(9))
            throw new AssertionError("AVL import/search failed");
        System.out.println("PASS Yasir AVL user-ID insert/search with rotations");
    }
}
