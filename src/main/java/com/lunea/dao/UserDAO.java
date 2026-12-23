package com.lunea.dao;

import com.lunea.entity.CustomerEntity;
import com.lunea.entity.EmployeeEntity;
import com.lunea.entity.RoleEntity;
import com.lunea.entity.SkinTypeEntity;
import com.lunea.entity.UserEntity;
import com.lunea.entity.enums.EUserStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public class UserDAO {
    public Optional<UserEntity> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(UserEntity.class, id));
    }

    public Optional<UserEntity> findByEmail(EntityManager em, String normalizedEmail) {
            return em.createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class)
                .setParameter("email", normalizedEmail)
                .getResultList()
                .stream()
                .findFirst();
    }

    public boolean existsByEmail(EntityManager em, String normalizeEmail) {
        Long count = em.createQuery("SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email", Long.class)
            .setParameter("email", normalizeEmail)
            .getSingleResult();

        return count > 0;
    }

    public Optional<CustomerEntity> findCustomerWithSkinType(EntityManager em, Long customerId) {
        return em.createQuery(
                "SELECT c FROM CustomerEntity c LEFT JOIN FETCH c.skinType WHERE c.id = :id",
                CustomerEntity.class)
            .setParameter("id", customerId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<SkinTypeEntity> findAllSkinTypes(EntityManager em) {
        return em.createQuery("SELECT s FROM SkinTypeEntity s ORDER BY s.name ASC", SkinTypeEntity.class)
            .getResultList();
    }

    public List<EmployeeEntity> findAllEmployees(EntityManager em) {
        return em.createQuery(
                "SELECT e FROM EmployeeEntity e JOIN FETCH e.role ORDER BY e.id DESC",
                EmployeeEntity.class)
            .getResultList();
    }

    public Optional<EmployeeEntity> findEmployeeWithRole(EntityManager em, Long employeeId) {
        return em.createQuery("SELECT e FROM EmployeeEntity e JOIN FETCH e.role WHERE e.id = :id", EmployeeEntity.class)
            .setParameter("id", employeeId)
            .getResultList()
            .stream()
            .findFirst();
    }

    public List<CustomerEntity> findAllCustomers(EntityManager em) {
        return em.createQuery(
                "SELECT c FROM CustomerEntity c LEFT JOIN FETCH c.skinType "
                    + "ORDER BY c.createdAt DESC, c.id DESC",
                CustomerEntity.class)
            .getResultList();
    }

    public Optional<CustomerEntity> findCustomerById(EntityManager em, Long customerId) {
        return Optional.ofNullable(em.find(CustomerEntity.class, customerId));
    }

    public Optional<CustomerEntity> lockActiveCustomer(EntityManager em, Long customerId) {
        return Optional.ofNullable(em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE))
            .filter(CustomerEntity::isActive);
    }

    public List<RoleEntity> findAllRoles(EntityManager em) {
        return em.createQuery("SELECT r FROM RoleEntity r ORDER BY r.id ASC", RoleEntity.class)
            .getResultList();
    }

    public Optional<RoleEntity> findRoleById(EntityManager em, Long roleId) {
        return Optional.ofNullable(em.find(RoleEntity.class, roleId));
    }

    public List<EmployeeEntity> lockActiveAdmins(EntityManager em) {
        return em.createQuery(
                "SELECT e FROM EmployeeEntity e "
                    + "WHERE e.role.name = :adminRole AND e.status = :active "
                    + "ORDER BY e.id ASC",
                EmployeeEntity.class)
            .setParameter("adminRole", RoleEntity.ADMIN)
            .setParameter("active", EUserStatus.ACTIVE)
            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
            .getResultList();
    }
}
