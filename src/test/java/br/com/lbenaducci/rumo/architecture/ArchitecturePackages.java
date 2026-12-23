package br.com.lbenaducci.rumo.architecture;

@SuppressWarnings("PMD.DataClass")
public final class ArchitecturePackages {
  public static final String ROOT = "br.com.lbenaducci.rumo";
  public static final String PROJECT = ROOT + "..";

  private static final String ANY_FEATURE = ROOT + ".features.*";

  public static final String DOMAIN = ANY_FEATURE + ".domain..";
  public static final String MODELS = ANY_FEATURE + ".domain.models..";
  public static final String DATATYPES = ANY_FEATURE + ".domain.models.datatypes..";
  public static final String ENTITIES = ANY_FEATURE + ".domain.models.entities..";
  public static final String VALUE_OBJECTS = ANY_FEATURE + ".domain.models.valueobjects..";
  public static final String REPOSITORIES = ANY_FEATURE + ".domain.repositories..";

  public static final String APPLICATION = ANY_FEATURE + ".application..";
  public static final String QUERIES = ANY_FEATURE + ".application.queries.*..";
  public static final String USE_CASES = ANY_FEATURE + ".application.usecases.*..";

  private ArchitecturePackages() {}
}
