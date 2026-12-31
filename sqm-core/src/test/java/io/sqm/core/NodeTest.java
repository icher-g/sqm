package io.sqm.core;

import io.sqm.core.walk.NodeVisitor;
import org.junit.jupiter.api.Test;

import static io.sqm.dsl.Dsl.col;
import static io.sqm.dsl.Dsl.lit;
import static org.junit.jupiter.api.Assertions.assertSame;

class NodeTest {
    @Test
    void resolvesInterfacesForDifferentNodeImplementations() {
        assertSame(ColumnExpr.class, col("name").getTopLevelInterface());
        assertSame(LiteralExpr.class, lit(1).getTopLevelInterface());
        assertSame(ColumnExpr.class, col("id").getTopLevelInterface());
    }

    @Test
    void selectsTheFirstDirectNodeInterfaceAndFallsBackToTheConcreteClass() {
        assertSame(TestDialectNode.class, new DirectNode().getTopLevelInterface());
        assertSame(InheritedNode.class, new InheritedNode().getTopLevelInterface());
    }

    private interface TestDialectNode extends DialectNode {
    }

    private static class DirectNode implements Cloneable, TestDialectNode, DialectNode {
        @Override
        public <R> R accept(NodeVisitor<R> visitor) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class InheritedNode extends DirectNode {
    }
}
