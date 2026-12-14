package database.bonho;

import database.PhienGiaoDich;
import database.entity.TokenDaDung;
import database.repo.TokenDaDungRepo;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <<repository>> Triển khai bộ nhớ cho bảng `token_da_dung`.
 */
public class TokenDaDungBoNho implements TokenDaDungRepo {

    private final KhoDuLieuBoNho kho_du_lieu;

    public TokenDaDungBoNho(KhoDuLieuBoNho kho_du_lieu) {
        this.kho_du_lieu = kho_du_lieu;
    }

    @Override
    public void luuTokenDaDung(PhienGiaoDich phien_gd, String hash_token, long id_bau_cu, Instant t_khoi_su_dung) {
        if (kho_du_lieu.bang_token_da_dung.containsKey(hash_token)) {
            throw new IllegalStateException("Token ẩn danh này đã được sử dụng trước đó (chống phát lại)");
        }
        kho_du_lieu.bang_token_da_dung.put(
                hash_token,
                new TokenDaDung(hash_token, id_bau_cu, t_khoi_su_dung, Instant.now().truncatedTo(ChronoUnit.MICROS))
        );
    }

    @Override
    public Set<String> layTapHashTokenTheoBauCu(PhienGiaoDich phien_gd, long id_bau_cu) {
        return kho_du_lieu.bang_token_da_dung.values().stream()
                .filter(tok -> tok.id_bau_cu() == id_bau_cu)
                .map(TokenDaDung::hash_token)
                .collect(Collectors.toSet());
    }
}
