package database.repo;

import database.PhienGiaoDich;

import java.time.Instant;
import java.util.Set;

/**
 * <<repository>> Giao diện truy vấn bảng `token_da_dung`.
 */
public interface TokenDaDungRepo {

    void luuTokenDaDung(PhienGiaoDich phien_gd, String hash_token, long id_bau_cu, Instant t_khoi_su_dung);

    Set<String> layTapHashTokenTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu);
}
