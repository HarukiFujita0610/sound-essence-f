package jp.co.sss.shop.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * イベント・コンペ情報のエンティティクラス
 *
 * @author NOT_NULL
 */
@Entity
@Table(name = "events")
public class Event {

	/**
	 * イベントID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "events_seq_gen")
	@SequenceGenerator(name = "events_seq_gen", sequenceName = "events_seq", allocationSize = 1)
	private Integer id;

	/**
	 * イベント名
	 */
	@Column(name = "name")
	private String name;

	/**
	 * イベント説明
	 */
	@Column(name = "description")
	private String description;

	/**
	 * 主催者
	 */
	@Column(name = "organizer")
	private String organizer;

	/**
	 * 開催開始日
	 */
	@Column(name = "start_date")
	private LocalDate startDate;

	/**
	 * 開催終了日
	 */
	@Column(name = "end_date")
	private LocalDate endDate;

	/**
	 * 参考URL
	 */
	@Column(name = "reference_url")
	private String referenceUrl;

	/**
	 * 削除フラグ 0:未削除、1:削除済み
	 */
	@Column(name = "delete_flag")
	private String deleteFlag;

	/**
	 * イベントとカテゴリの紐づけ
	 */
	@OneToMany(mappedBy = "event")
	private List<EventCategory> eventCategories;

	/**
	 * コンストラクタ
	 */
	public Event() {
	}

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
	 * イベントカテゴリ紐づけの取得
	 * @return イベントカテゴリ紐づけのリスト
	 */
	public List<EventCategory> getEventCategories() {
		return eventCategories;
	}

	/**
	 * イベントカテゴリ紐づけのセット
	 * @param eventCategories イベントカテゴリ紐づけのリスト
	 */
	public void setEventCategories(List<EventCategory> eventCategories) {
		this.eventCategories = eventCategories;
	}
}
