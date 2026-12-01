package mashup.model;

public final class MovieModelFactory {

    private static final MovieModel INSTANCE = createModel();

    private MovieModelFactory() {
    }

    public static MovieModel getModel() {
        return INSTANCE;
    }

    private static MovieModel createModel() {
        MovieModel model = new MovieModelImpl();
        MovieCatalogLoader.load(model);
        return model;
    }
}
