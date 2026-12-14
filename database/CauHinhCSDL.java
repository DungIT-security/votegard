package database;

import java.util.Objects;

/**
 * <<config>> Cấu hình kết nối MySQL 8.0 cho hệ thống VoteGuard.
 */
public record CauHinhCSDL(
        String url_jdbc,
        String ten_nguoi_dung,
        String mat_khau,
        String ten_driver
) {
    public static final String URL_MAC_DINH =
            "jdbc:mysql://localhost:3306/votegard_java?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";

    public CauHinhCSDL {
        Objects.requireNonNull(url_jdbc, "url_jdbc không được null");
        Objects.requireNonNull(ten_nguoi_dung, "ten_nguoi_dung không được null");
        Objects.requireNonNull(mat_khau, "mat_khau không được null");
        if (ten_driver == null || ten_driver.isBlank()) {
            ten_driver = "com.mysql.cj.jdbc.Driver";
        }
    }

    public static CauHinhCSDL macDinh() {
        String env_url = System.getenv("VOTEGUARD_DB_URL");
        String env_user = System.getenv("VOTEGUARD_DB_USER");
        String env_pass = System.getenv("VOTEGUARD_DB_PASS");
        return new CauHinhCSDL(
                (env_url != null && !env_url.isBlank()) ? env_url : URL_MAC_DINH,
                (env_user != null && !env_user.isBlank()) ? env_user : "root",
                env_pass != null ? env_pass : "",
                "com.mysql.cj.jdbc.Driver"
        );
    }
}
