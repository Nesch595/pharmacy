package org.example.factory;

import org.example.service.*;

public interface ServiceFactory {
    IAuthService createAuthService();

    IUserManagementService createUserManagementService();

    IMedicineService createMedicineService();

    ISaleProcessingService createSaleProcessingService();

    ISalesStatisticsService createSalesStatisticsService();
}
