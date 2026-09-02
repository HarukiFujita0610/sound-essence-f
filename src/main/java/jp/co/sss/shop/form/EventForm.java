package jp.co.sss.shop.form;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import jp.co.sss.shop.annotation.EventCheck;

/**
 * イベント・コンペ情報のフォーム
 *
 * @author NOT_NULL
 */
@EventCheck
public class EventForm implements Serializable {

	/**
	 * イベントID
	 */
	private Integer id;

	/**
	 * イベント名
	 */
	@NotBlank
	@Size(min = 1, max = 100, message = "{text.maxsize.message}")
	private String name;

	/**
	 * イベント説明
	 */
	@Size(min = 0, max = 400, message = "{text.maxsize.message}")
	private String description;

	/**
	 * 主催者
	 */
	@Size(min = 0, max = 100, message = "{text.maxsize.message}")
	private String organizer;

	/**
	 * 開催開始日
	 */
	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate startDate;

	/**
	 * 開催終了日
	 */
	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate endDate;

	/**
	 * 参考URL(任意入力。未入力、またはhttp(s)://で始まる形式のみ許可)
	 */
	@Size(max = 255, message = "{text.maxsize.message}")
	@Pattern(regexp = "^(https?://.+)?$", message = "{eventForm.referenceUrl.pattern.message}")
	private String referenceUrl;

	/**
	 * カテゴリID(管理者が手動で選択したもの。任意)
	 * 手動・自動あわせて1件も紐付かない場合は、コントローラ側でエラーとする。
	 */
	private List<Integer> categoryIds;

	/**
	 * カテゴリ名(確認画面表示用。手動で選択したもの)
	 */
	private List<String> categoryNames;

	/**
	 * 自動判定で紐付けられるカテゴリID(手動選択と重複するものは除く)
	 */
	private List<Integer> autoCategoryIds;

	/**
	 * 自動判定で紐付けられるカテゴリ名(確認画面表示用)
	 */
	private List<String> autoCategoryNames;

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
	 * カテゴリIDの取得
	 * @return カテゴリID
	 */
	public List<Integer> getCategoryIds() {
		return categoryIds;
	}

	/**
	 * カテゴリIDのセット
	 * @param categoryIds カテゴリID
	 */
	public void setCategoryIds(List<Integer> categoryIds) {
		this.categoryIds = categoryIds;
	}

	/**
	 * カテゴリ名の取得
	 * @return カテゴリ名
	 */
	public List<String> getCategoryNames() {
		return categoryNames;
	}

	/**
	 * カテゴリ名のセット
	 * @param categoryNames カテゴリ名
	 */
	public void setCategoryNames(List<String> categoryNames) {
		this.categoryNames = categoryNames;
	}

	/**
	 * 自動判定カテゴリIDの取得
	 * @return 自動判定カテゴリID
	 */
	public List<Integer> getAutoCategoryIds() {
		return autoCategoryIds;
	}

	/**
	 * 自動判定カテゴリIDのセット
	 * @param autoCategoryIds 自動判定カテゴリID
	 */
	public void setAutoCategoryIds(List<Integer> autoCategoryIds) {
		this.autoCategoryIds = autoCategoryIds;
	}

	/**
	 * 自動判定カテゴリ名の取得
	 * @return 自動判定カテゴリ名
	 */
	public List<String> getAutoCategoryNames() {
		return autoCategoryNames;
	}

	/**
	 * 自動判定カテゴリ名のセット
	 * @param autoCategoryNames 自動判定カテゴリ名
	 */
	public void setAutoCategoryNames(List<String> autoCategoryNames) {
		this.autoCategoryNames = autoCategoryNames;
	}
}
