
package com.parcel.service;

import com.parcel.model.Driver;
import com.parcel.repository.DriverRepository;
import java.sql.SQLException;
import java.util.List;

public class DriverService {
    private final DriverRepository repository =
            new DriverRepository();
    public boolean validateDriverName(String name) {
        return name != null
                && name.trim().length() >= 2
                && name.trim().length() <= 50;
    }

    public boolean validatePhoneNumber(String phoneNumber) {
        return phoneNumber != null
                && phoneNumber.matches("07[0-9]{8}");
    }

    public Driver registerDriver(int id, String name,
                                 String phoneNumber) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (!validateDriverName(name)) {
            throw new IllegalArgumentException("Invalid name");
        }

        if (!validatePhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone");
        }

        return new Driver(id, name, phoneNumber, true);
    }

    public boolean updateDriver(Driver driver, String name,
                                String phoneNumber) {

        if (driver == null
                || !validateDriverName(name)
                || !validatePhoneNumber(phoneNumber)) {
            return false;
        }

        driver.setName(name);
        driver.setPhoneNumber(phoneNumber);

        return true;
    }

    public Driver registerDriverInDatabase(
            int id, String name, String phoneNumber)
            throws SQLException {

        Driver driver = registerDriver(
                id, name, phoneNumber);

        repository.save(driver);

        return driver;
    }

    public List<Driver> getAllDrivers()
            throws SQLException {

        return repository.findAll();
    }

    public boolean updateDriverInDatabase(
            Driver driver, String name,
            String phoneNumber) throws SQLException {

        if (driver == null) {
            return false;
        }

        Driver updatedDriver = new Driver(
                driver.getDriverId(),
                driver.getName(),
                driver.getPhoneNumber(),
                driver.isAvailable());

        if (!updateDriver(updatedDriver, name, phoneNumber)) {
            return false;
        }

        if (!repository.update(updatedDriver)) {
            return false;
        }

        driver.setName(name);
        driver.setPhoneNumber(phoneNumber);

        return true;
    }

}
