public class ProductDAO {
    private SessionFactory sessionFactory;
    
    public ProductDAO() {
        try {
            Configuration configuration = new Configuration().configure();
            StandardServiceRegistryBuilder registry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());
            sessionFactory = configuration.buildSessionFactory(registry.build());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public List<Product> getAllProducts() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Product", Product.class).list();
        }
    }
    
    public Product getProductById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Product.class, id);
        }
    }
    
    public boolean updateProductStock(int productId, int quantity) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            
            Product product = session.get(Product.class, productId);
            if (product != null && product.getStock() >= quantity) {
                product.setStock(product.getStock() - quantity);
                session.update(product);
                transaction.commit();
                return true;
            }
            
            transaction.rollback();
            return false;
        }
    }
    
    public void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}