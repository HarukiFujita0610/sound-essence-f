package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.co.sss.shop.entity.Product;

/**
 * itemsテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {

	/**
	 * 商品情報を登録日付順に取得 管理者機能で利用
	 * @param deleteFlag 削除フラグ
	 * @param pageable ページング情報
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT DISTINCT i FROM Product i JOIN ProductCategory pc ON pc.product = i WHERE i.deleteFlag =:deleteFlag ORDER BY i.insertDate DESC,i.id DESC")
	Page<Product> findByDeleteFlagOrderByInsertDateDescPage(
        @Param(value = "deleteFlag") String deleteFlag, Pageable pageable);

	/**
	 * 商品情報を削除済みも含めて全件取得(管理者機能の一覧で「削除済み商品を表示する」チェック時に利用)
	 * 未削除の商品を先に、削除済みの商品を後に表示するため、削除フラグの昇順を第一ソートキーとする
	 * @param pageable ページング情報
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT DISTINCT i FROM Product i JOIN ProductCategory pc ON pc.product = i ORDER BY i.deleteFlag ASC, i.insertDate DESC, i.id DESC")
	Page<Product> findAllOrderByDeleteFlagAndInsertDateDescPage(Pageable pageable);

	/**
	 * 商品情報を、カテゴリ・BPM範囲・キー(いずれも指定時のみ)で絞り込み、新しい順に取得(一般会員の商品一覧で利用)
	 * @param deleteFlag 削除フラグ
	 * @param categoryId カテゴリID(nullの場合は全カテゴリ対象)
	 * @param bpmMin BPM下限(nullの場合は下限指定なし)
	 * @param bpmMax BPM上限(nullの場合は上限指定なし)
	 * @param keySignature キー(調)(nullの場合は指定なし)
	 * @param pageable ページング情報
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT DISTINCT i FROM Product i JOIN ProductCategory pc ON pc.product = i "
			+ "WHERE i.deleteFlag =:deleteFlag AND (:categoryId IS NULL OR pc.category.id =:categoryId) "
			+ "AND (:bpmMin IS NULL OR i.bpm >= :bpmMin) "
			+ "AND (:bpmMax IS NULL OR i.bpm <= :bpmMax) "
			+ "AND (:keySignature IS NULL OR i.keySignature = :keySignature) "
			+ "ORDER BY i.insertDate DESC,i.id DESC")
	Page<Product> findByDeleteFlagAndFiltersOrderByInsertDateDescPage(
			@Param(value = "deleteFlag") String deleteFlag, @Param(value = "categoryId") Integer categoryId,
			@Param(value = "bpmMin") Integer bpmMin, @Param(value = "bpmMax") Integer bpmMax,
			@Param(value = "keySignature") String keySignature,
			Pageable pageable);

	/**
	 * 商品IDと削除フラグを条件に検索（管理者機能で利用）
	 * @param id 商品ID
	 * @param deleteFlag 削除フラグ
	 * @return 商品エンティティ
	 */
	public Product findByIdAndDeleteFlag(Integer id, String deleteFlag);

	/**
	 * 商品名と削除フラグを条件に検索 (ItemValidatorで利用)
	 * @param name 商品名
	 * @param notDeleted 削除フラグ
	 * @return 商品エンティティ
	 */
	public Product findByNameAndDeleteFlag(String name, String notDeleted);

	/**
	 * 総ダウンロード数をアトミックに1加算(音声ファイルダウンロード時に利用)
	 * @param id 商品ID
	 */
	@Modifying
	@Query("UPDATE Product p SET p.downloadCount = COALESCE(p.downloadCount, 0) + 1 WHERE p.id = :id")
	void incrementDownloadCount(@Param(value = "id") Integer id);

	/**
	 * 指定した商品(除外対象)を除き、指定したカテゴリのいずれかに属する商品を、新しい順に取得(関連商品表示で利用)
	 * @param deleteFlag 削除フラグ
	 * @param excludeId 除外する商品ID(表示中の商品自身)
	 * @param categoryIds 対象のカテゴリIDリスト
	 * @param pageable ページング情報(表示件数の上限に利用)
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT DISTINCT p FROM Product p JOIN ProductCategory pc ON pc.product = p "
			+ "WHERE p.deleteFlag = :deleteFlag AND p.id <> :excludeId AND pc.category.id IN :categoryIds "
			+ "ORDER BY p.insertDate DESC, p.id DESC")
	Page<Product> findRelatedProducts(
			@Param(value = "deleteFlag") String deleteFlag,
			@Param(value = "excludeId") Integer excludeId,
			@Param(value = "categoryIds") List<Integer> categoryIds,
			Pageable pageable);

	/**
	 * 指定したカテゴリのいずれかに属する商品を、新しい順に取得(イベント詳細のおすすめ商品表示で利用)
	 * @param deleteFlag 削除フラグ
	 * @param categoryIds 対象のカテゴリIDリスト
	 * @param pageable ページング情報(表示件数の上限に利用)
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT DISTINCT p FROM Product p JOIN ProductCategory pc ON pc.product = p "
			+ "WHERE p.deleteFlag = :deleteFlag AND pc.category.id IN :categoryIds "
			+ "ORDER BY p.insertDate DESC, p.id DESC")
	Page<Product> findByCategoryIdsForRecommend(
			@Param(value = "deleteFlag") String deleteFlag,
			@Param(value = "categoryIds") List<Integer> categoryIds,
			Pageable pageable);
}
