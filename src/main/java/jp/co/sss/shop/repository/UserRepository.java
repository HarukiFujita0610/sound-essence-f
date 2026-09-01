package jp.co.sss.shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.co.sss.shop.entity.User;

/**
 * usersテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface UserRepository extends JpaRepository<User, Integer> {

	/**
	 * メールアドレスに該当する会員情報を検索（メールアドレスのみ） Validatorで利用
	 * @param email メールアドレス
	 * @return 会員エンティティ
	 */
	User findByEmail(String email);

	/**
	 * メールアドレスと削除フラグに該当する会員情報を検索 Validatorで利用
	 * @param email メールアドレス
	 * @param deleteFlag 削除フラグ
	 * @return 会員エンティティ
	 */
	User findByEmailAndDeleteFlag(String email, String deleteFlag);

	/**
	 * 会員情報をログインユーザ権限を条件に登録日付降順に取得 (管理者機能で利用)
	 * @param deleteFlag 削除フラグ
	 * @param authority 権限
	 * @param pageable ページング情報
	 * @return 会員エンティティのページオブジェクト
	 */
	@Query("SELECT u FROM User u WHERE u.deleteFlag =:deleteFlag AND u.authority >= :authority ORDER BY u.insertDate DESC,u.id DESC")
	Page<User> findUsersListOrderByInsertDate(
			@Param("deleteFlag") String deleteFlag, @Param("authority") int authority, Pageable pageable);

	/**
	 * 会員IDと削除フラグを条件に検索
	 * @param id 会員ID
	 * @param notDeleted 削除フラグ
	 * @return 会員エンティティ
	 */
	User findByIdAndDeleteFlag(Integer id, String notDeleted);

	//add 

	/**
	 * メールアドレスとパスワードに該当する会員情報を検索 ログイン処理で利用（追加）
	 * @param email メールアドレス
	 * @param password パスワード
	 * @return 会員エンティティ
	 */
	User findByEmailAndPassword(String email, String password);

}
