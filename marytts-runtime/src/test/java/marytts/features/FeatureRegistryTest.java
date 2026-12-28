package marytts.features;

import static org.junit.Assert.*;

import java.util.Locale;
import java.util.StringTokenizer;

import org.junit.Before;
import org.junit.Test;

public class FeatureRegistryTest {

	private FeatureProcessorManager manager;
	private String someFeature;

	@Before
	public void setUp() throws Exception {
		System.setProperty(".allophoneset", "jar:/marytts/features/allophones.ROOT.xml");
		manager = new FeatureProcessorManager(Locale.ROOT);
		someFeature = new StringTokenizer(manager.listFeatureProcessorNames()).nextToken();
	}

	@Test
	public void sameManagerAndFeaturesReturnCachedComputer() {
		TargetFeatureComputer first = FeatureRegistry.getTargetFeatureComputer(manager, someFeature);
		TargetFeatureComputer second = FeatureRegistry.getTargetFeatureComputer(manager, someFeature);
		assertSame(first, second);
	}

	@Test
	public void nullFeaturesAreCachedAsAllFeatures() {
		TargetFeatureComputer implicit = FeatureRegistry.getTargetFeatureComputer(manager, null);
		TargetFeatureComputer explicit = FeatureRegistry.getTargetFeatureComputer(manager, manager.listFeatureProcessorNames());
		assertSame(implicit, explicit);
	}

	@Test
	public void differentFeaturesReturnDifferentComputers() {
		TargetFeatureComputer some = FeatureRegistry.getTargetFeatureComputer(manager, someFeature);
		TargetFeatureComputer all = FeatureRegistry.getTargetFeatureComputer(manager, null);
		assertNotSame(some, all);
	}

	@Test
	public void differentManagersReturnDifferentComputers() throws Exception {
		FeatureProcessorManager otherManager = new FeatureProcessorManager(Locale.ROOT);
		TargetFeatureComputer first = FeatureRegistry.getTargetFeatureComputer(manager, someFeature);
		TargetFeatureComputer second = FeatureRegistry.getTargetFeatureComputer(otherManager, someFeature);
		assertNotSame(first, second);
	}
}
