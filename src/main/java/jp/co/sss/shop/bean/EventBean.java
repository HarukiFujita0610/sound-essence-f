package jp.co.sss.shop.bean;

import java.time.LocalDate;
import java.util.List;

/**
 * イベント・コンペ情報クラス
 *
 * @author NOT_NULL
 */
public class EventBean {

	/**
	 * イベントID
	 */
	private Integer id;

	/**
	 * イベント名
	 */
	private String name;

	/**
	 * イベント説明
	 */
	private String description;

	/**
	 * 主催者
	 */
	private String organizer;

	/**
	 * 開催開始日
	 */
	private LocalDate startDate;

	/**
	 * 開催終了日
	 */
	private LocalDate endDate;

	/**
	 * 参考URL
	 */
	private String referenceUrl;

	/**
	 * 削除フラグ
	 */
	private String deleteFlag;

	/**
	 * カテゴリID(リスト型)
	 */
	private List<Integer> categoryIds;

	/**
	 * カテゴリ名(リスト型)
	 */
	private List<String> categoryNames;

	/**
	 * 開催中かどうか(一覧・詳細の「開催中」バッジ表示用)
	 */
	private boolean ongoing;

	/**
	 * イベントIDの取得
	 * @return イベントID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * イベントIDのセット
	 * @param id イベントID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * イベント名の取得
	 * @return イベント名
	 */
	public String getName() {
		return name;
	}

	/**
	 * イベント名のセット
	 * @param name イベント名
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * イベント説明の取得
	 * @return イベント説明
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * イベント説明のセット
	 * @param description イベント説明
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * 主催者の取得
	 * @return 主催者
	 */
	public String getOrganizer() {
		return organizer;
	}

	/**
	 * 主催者のセット
	 * @param organizer 主催者
	 */
	public void setOrganizer(String organizer) {
		this.organizer = organizer;
	}

	/**
	 * 開催開始日の取得
	 * @return 開催開始日
	 */
	public LocalDate getStartDate() {
		return startDate;
	}

	/**
	 * 開催開始日のセット
	 * @param startDate 開催開始日
	 */
	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	/**
	 * 開催終了日の取得
	 * @return 開催終了日
	 */
	public LocalDate getEndDate() {
		return endDate;
	}

	/**
	 * 開催終了日のセット
	 * @param endDate 開催終了日
	 */
	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	/**
	 * 参考URLの取得
	 * @return 参考URL
	 */
	public String getReferenceUrl() {
		return referenceUrl;
	}

	/**
	 * 参考URLのセット
	 * @param referenceUrl 参考URL
	 */
	public void setReferenceUrl(String referenceUrl) {
		this.referenceUrl = referenceUrl;
	}

	/**
	 * 削除フラグの取得
	 * @return 削除フラグ
	 */
	public String getDeleteFlag() {
		return deleteFlag;
	}

	/**
	 * 削除フラグのセット
	 * @param deleteFlag 削除フラグ
	 */
	public void setDeleteFlag(String deleteFlag) {
		this.deleteFlag = deleteFlag;
	}

	/**
	 * カテゴリIDリストの取得
	 * @return カテゴリIDリスト
	 */
	public List<Integer> getCategoryIds() {
		return categoryIds;
	}

	/**
	 * カテゴリIDリストのセット
	 * @param categoryIds カテゴリIDリスト
	 */
	public void setCategoryIds(List<Integer> categoryIds) {
		this.categoryIds = categoryIds;
	}

	/**
	 * カテゴリ名リストの取得
	 * @return カテゴリ名リスト
	 */
	public List<String> getCategoryNames() {
		return categoryNames;
	}

	/**
	 * カテゴリ名リストのセット
	 * @param categoryNames カテゴリ名リスト
	 */
	public void setCategoryNames(List<String> categoryNames) {
		this.categoryNames = categoryNames;
	}

	/**
	 * 開催中かどうかの取得
	 * @return 開催中かどうか
	 */
	public boolean isOngoing() {
		return ongoing;
	}

	/**
	 * 開催中かどうかのセット
	 * @param ongoing 開催中かどうか
	 */
	public void setOngoing(boolean ongoing) {
		this.ongoing = ongoing;
	}
}
