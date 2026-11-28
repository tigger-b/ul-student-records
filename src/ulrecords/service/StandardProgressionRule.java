package ulrecords.service;

/**
 * The standard progression rule for undergraduate and taught
 * programmes: a minimum QCA of 2.00 (Handbook 2026/27, AR 1.5.3).
 *
 * @author Tadhg Bryant
 * @version 28 Nov 2026
 */
public class StandardProgressionRule extends ProgressionRule {

    /**
     * Gets the minimum QCA for standard programmes.
     *
     * @return 2.0
     */
    @Override
    public double getMinimumQca() {
        return 2.0;
    }
}