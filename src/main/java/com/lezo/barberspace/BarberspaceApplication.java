package com.lezo.barberspace;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class BarberspaceApplication implements CommandLineRunner {

    @Autowired
    JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(BarberspaceApplication.class, args);
    }

    @Override
    public void run(String... args) {
        runJDBC();
    }

    void runJDBC() {
        jdbcTemplate.execute("DROP TABLE appointment IF EXISTS");
        jdbcTemplate.execute("DROP TABLE service IF EXISTS");
        jdbcTemplate.execute("""
                CREATE TABLE service(
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    category VARCHAR(30) NOT NULL,
                    description VARCHAR(500),
                    duration_min INT NOT NULL,
                    price DECIMAL(8,2) NOT NULL,
                    rating DECIMAL(2,1),
                    image_url VARCHAR(255)
                )""");
        jdbcTemplate.execute("""
                CREATE TABLE appointment(
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    client_name VARCHAR(100) NOT NULL,
                    phone VARCHAR(20) NOT NULL,
                    barber_name VARCHAR(100),
                    start_time TIMESTAMP NOT NULL,
                    service_id BIGINT NOT NULL REFERENCES service(id)
                )""");

        String insert = "INSERT INTO service(name, category, description, duration_min, price, rating, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(insert, "Чоловіча стрижка", "HAIRCUT",
                "Класична або сучасна стрижка ножицями та машинкою, миття голови, укладка.", 60, 550, 4.9, "img/haircut.jpg");
        jdbcTemplate.update(insert, "Фейд", "HAIRCUT",
                "Плавний перехід від шкіри до довжини: skin, low, mid або high fade.", 60, 600, 5.0, "img/fade.jpg");
        jdbcTemplate.update(insert, "Моделювання бороди", "BEARD",
                "Форма бороди під тип обличчя, контури небезпечною бритвою, догляд олією.", 30, 350, 4.8, "img/beard.jpg");
        jdbcTemplate.update(insert, "Королівське гоління", "CARE",
                "Гоління небезпечною бритвою з гарячим рушником і доглядом після гоління.", 45, 450, 4.7, "img/shave.jpg");
        jdbcTemplate.update(insert, "Стрижка + борода", "COMBO",
                "Повний образ: стрижка, моделювання бороди, гарячий рушник.", 90, 800, 5.0, "img/combo.jpg");
    }
}
