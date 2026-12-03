import Phylogeny.Node;
import Phylogeny.UPGMA;
import Phylogeny.Tree;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class NewickWriterTest {

    private final Locale originalLocale = Locale.getDefault();

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    @Test
    void singleLeaf() {
        assertEquals("a;", Tree.writeNewick(new Node("a")));
    }

    @Test
    void cherry() {
        Node root = new Node(null);
        Node.connect(root, new Node("a"), 1.5);
        Node.connect(root, new Node("b"), 2.5);

        assertEquals("(a:1.500000,b:2.500000);", Tree.writeNewick(root));
    }

    @Test
    void nestedTree() {
        Node root = new Node(null);
        Node ab = new Node(null);
        Node.connect(ab, new Node("a"), 1.0);
        Node.connect(ab, new Node("b"), 1.0);
        Node.connect(root, ab, 1.0);
        Node.connect(root, new Node("c"), 2.0);

        assertEquals("((a:1.000000,b:1.000000):1.000000,c:2.000000);", Tree.writeNewick(root));
    }

    @Test
    void rootHasNoBranchLengthAndStringEndsWithSemicolon() {
        Node root = new Node(null);
        Node.connect(root, new Node("a"), 1.0);
        Node.connect(root, new Node("b"), 1.0);

        String newick = Tree.writeNewick(root);

        assertTrue(newick.endsWith(");"), newick);
        assertEquals(1, newick.chars().filter(c -> c == ';').count());
    }

    @Test
    void multifurcatingNodeWritesAllChildren() {
        // the final node of neighbor joining has three neighbors
        Node center = new Node(null);
        Node.connect(center, new Node("a"), 1.0);
        Node.connect(center, new Node("b"), 2.0);
        Node.connect(center, new Node("c"), 3.0);

        assertEquals("(a:1.000000,b:2.000000,c:3.000000);", Tree.writeNewick(center));
    }

    @Test
    void edgeBackToTheParentIsNotWrittenAsChild() {
        Node root = new Node(null);
        Node inner = new Node(null);
        Node.connect(inner, new Node("a"), 1.0);
        Node.connect(inner, new Node("b"), 1.0);
        Node.connect(root, inner, 0.5);
        Node.connect(root, new Node("c"), 1.5);

        String newick = Tree.writeNewick(root);

        // each label exactly once, so the undirected edges were not followed backwards
        for (String label : new String[]{"a", "b", "c"}) {
            assertEquals(1, newick.chars().filter(ch -> ch == label.charAt(0)).count(), newick);
        }
    }

    @Test
    void usesDecimalPointRegardlessOfDefaultLocale() {
        Locale.setDefault(Locale.GERMANY);
        Node root = new Node(null);
        Node.connect(root, new Node("a"), 1.5);
        Node.connect(root, new Node("b"), 2.5);

        assertEquals("(a:1.500000,b:2.500000);", Tree.writeNewick(root));
    }

    @Test
    void zeroBranchLengthIsWritten() {
        Node root = new Node(null);
        Node.connect(root, new Node("a"), 0.0);
        Node.connect(root, new Node("b"), 1.0);

        assertEquals("(a:0.000000,b:1.000000);", Tree.writeNewick(root));
    }

    @Test
    void worksWithUpgmaNodes() {
        UPGMA.UPGMANode a = new UPGMA.UPGMANode("a");
        UPGMA.UPGMANode b = new UPGMA.UPGMANode("b");
        UPGMA.UPGMANode root = new UPGMA.UPGMANode(a, b, 2.0); // height 1, branch lengths 1 and 1

        assertEquals("(a:1.000000,b:1.000000);", Tree.writeNewick(root));
    }
}
