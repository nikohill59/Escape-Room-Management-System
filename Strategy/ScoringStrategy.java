package Strategy;

import Model.Session;

public interface ScoringStrategy {

	public abstract int calculateScore(Session session);

}
