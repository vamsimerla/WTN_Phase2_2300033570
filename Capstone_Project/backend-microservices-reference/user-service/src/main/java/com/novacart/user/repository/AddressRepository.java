package com.novacart.user.repository;

import com.novacart.user.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByAuthUserIdOrderByDefaultAddressDescCreatedAtDesc(Long authUserId);
}
