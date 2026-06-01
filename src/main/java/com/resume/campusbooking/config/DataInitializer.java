package com.resume.campusbooking.config;

import com.resume.campusbooking.domain.Venue;
import com.resume.campusbooking.repository.VenueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedVenues(VenueRepository venueRepository) {
        return args -> {
            if (venueRepository.count() > 0) {
                return;
            }
            venueRepository.saveAll(List.of(
                    new Venue("创新楼 301", "自习室", "创新楼 3 层", 24, "安静自习，配备电源和无线网络"),
                    new Venue("图书馆研讨室 A", "研讨室", "图书馆 2 层", 8, "适合小组讨论，配备白板"),
                    new Venue("图书馆研讨室 B", "研讨室", "图书馆 2 层", 12, "适合课程项目讨论，配备投影仪"),
                    new Venue("体育馆羽毛球场 1", "运动场地", "体育馆 1 层", 4, "标准羽毛球场地"),
                    new Venue("实验楼机房 202", "机房", "实验楼 2 层", 40, "配备 Windows 计算机和开发环境"),
                    new Venue("艺术中心排练室", "活动室", "艺术中心 1 层", 20, "适合社团排练和小型活动")
            ));
        };
    }
}
