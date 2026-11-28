package ulrecords.service;

/**
 * The progression rule for research (structured PhD) programmes,
 * which may require a higher minimum QCA of 3.00.
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public class ResearchProgressionRule extends ProgressionRule {

    /**
     * Gets the minimum QCA for research programmes.
     *
     * @return 3.0
     */
    @Override
    public double getMinimumQca() {
        return 3.0;
    }
}