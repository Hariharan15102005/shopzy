package com.shopzy.admin.repository;

import com.shopzy.admin.entity.StoreSetting;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreSettingRepository extends JpaRepository<StoreSetting, Long> {

    List<StoreSetting> findAllByOrderByCategoryAscSettingKeyAsc();

    Optional<StoreSetting> findBySettingKey(String settingKey);
}
