package org.example.factory;

import org.example.config.IConnectionProvider;
import org.example.config.PooledConnectionProvider;
import org.example.repository.*;
import org.example.service.*;

public class ConcreteServiceFactory implements ServiceFactory {
    private static ConcreteServiceFactory instance;
    private final IConnectionProvider connectionProvider;
    private final IMedicineRepository medicineRepository;
    private final IPharmacyRepository pharmacyRepository;
    private final IPharmacyMedicineRepository pmRepository;
    private final IUserRepository userRepository;
    private final ISaleRepository saleRepository;
    private final ISaleItemRepository saleItemRepository;
    private final ILoginService loginService;

    private ConcreteServiceFactory() {
        this.connectionProvider = new PooledConnectionProvider();
        this.medicineRepository = new MedicineRepository();
        this.pharmacyRepository = new PharmacyRepository();
        this.pmRepository = new PharmacyMedicineRepository();
        this.userRepository = new UserRepository();
        this.saleRepository = new SaleRepository();
        this.saleItemRepository = new SaleItemRepository();
        this.loginService = new LoginService(userRepository, connectionProvider);
    }

    public static synchronized ConcreteServiceFactory getInstance() {
        if (instance == null) {
            instance = new ConcreteServiceFactory();
        }
        return instance;
    }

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