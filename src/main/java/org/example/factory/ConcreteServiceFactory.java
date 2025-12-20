package org.example.factory;

import org.example.config.IConnectionProvider;
import org.example.repository.*;
import org.example.service.*;
import org.example.config.DataSourceConnectionProvider;

public class ConcreteServiceFactory implements ServiceFactory {
    private static final ConcreteServiceFactory INSTANCE = new ConcreteServiceFactory();

    private ConcreteServiceFactory() {}

    public static ConcreteServiceFactory getInstance() {
        return INSTANCE;
    }

    private final IConnectionProvider connectionProvider = new DataSourceConnectionProvider();

    private final IUserRepository userRepository = new UserRepository();
    private final IMedicineRepository medicineRepository = new MedicineRepository();
    private final IPharmacyRepository pharmacyRepository = new PharmacyRepository();
    private final ISaleRepository saleRepository = new SaleRepository();
    private final IPharmacyMedicineRepository pmRepository = new PharmacyMedicineRepository();
    private final ISaleItemRepository saleItemRepository = new SaleItemRepository();
    private final ILoginService loginService = new LoginService(userRepository, connectionProvider);

    @Override
    public IAuthService createAuthService() {
        return new AuthService(userRepository, connectionProvider, loginService);
    }

    @Override
    public IUserManagementService createUserManagementService() {
        return new UserManagementService(
                userRepository,
                connectionProvider,
                medicineRepository,
                saleRepository,
                pmRepository,
                saleItemRepository
        );
    }

    @Override
    public IMedicineService createMedicineService() {
        return new MedicineService(
                medicineRepository,
                pmRepository,
                pharmacyRepository,
                connectionProvider
        );
    }

    @Override
    public ISaleProcessingService createSaleProcessingService() {
        return new SaleProcessingService(
                connectionProvider,
                saleRepository,
                saleItemRepository,
                pmRepository
        );
    }

    @Override
    public ISalesStatisticsService createSalesStatisticsService() {
        return new SalesStatisticsService(connectionProvider, saleRepository);
    }
}