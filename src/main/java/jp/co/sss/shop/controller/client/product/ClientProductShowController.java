package jp.co.sss.shop.controller.client.product;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Favorite;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.bean.ProductBean;
import jp.co.sss.shop.util.Constant;
import jp.co.sss.shop.repository.FavoriteRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.UploadFileService;

/**
 * 商品管理 一覧表示機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientProductShowController {

	/**
	 * 関連商品の表示件数上限
	 */
	private static final int RELATED_ITEM_LIMIT = 4;

	/**
	 * NEW!バッジを表示する新着商品の件数
	 */
	private static final int NEW_ITEM_COUNT = 4;

	/**
	 * 商品情報
	 */
	@Autowired
	ProductRepository productRepository;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * 注文商品情報　リポジトリ(売れ筋順ソートで利用)
	 */
	@Autowired
	OrderItemRepository orderItemRepository;

	/**
	 * お気に入り情報　リポジトリ
	 */
	@Autowired
	FavoriteRepository favoriteRepository;

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * 画像・音声ファイルの再生/表示用URLを取得するサービス
	 */
	@Autowired
	UploadFileService uploadFileService;

	/**
	 * トップ画面 表示処理
	 *
	 * @param model    Viewとの値受渡し
	 * @return "index" トップ画面
	 */
	@RequestMapping(path = "/" , method = { RequestMethod.GET, RequestMethod.POST })
	public String index(Model model) {

    // 削除されてない商品を、新しい順で全件取得(Page型で返ってくる)
    Page<Product> productPage = productRepository.findByDeleteFlagOrderByInsertDateDescPage(
            Constant.NOT_DELETED, Pageable.unpaged());

    // Page型から、中身のListを取り出す
    List<Product> productList = productPage.getContent();

    // 新着4商品(新着順での上位4件)の商品IDを特定しておく(NEW!バッジ表示用)
    Set<Integer> newItemIds = new HashSet<>();
    for (int i = 0; i < productList.size() && i < NEW_ITEM_COUNT; i++) {
        newItemIds.add(productList.get(i).getId());
    }
	//ログイン中の会員のお気に入り情報を取得
	Set<Integer> favoriteProductIds = new HashSet<>();
	UserBean userBean = (UserBean) session.getAttribute("user");
	if(userBean != null) {
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user != null) {
			for (Favorite favorite : favoriteRepository.findByUser(user)) {
				favoriteProductIds.add(favorite.getProduct().getId());
			}
		}
	}

    // エンティティのリストをBeanのリストに変換
    List<ProductBean> productBeanList = beanTools.copyEntityListToProductBeanList(productList);

    // 新着4商品にNEW!バッジ用のフラグを立てる
    for (ProductBean productBean : productBeanList) {
        productBean.setNewItem(newItemIds.contains(productBean.getId()));
		productBean.setIsFavorite(favoriteProductIds.contains(productBean.getId()));
    }

    // Viewに渡す
    model.addAttribute("items", productBeanList);
    model.addAttribute("sortType", Constant.DEFAULT_SORT_TYPE);

    return "index";
}

	/**
	 * 商品一覧画面 表示処理
	 *
	 * @param categoryId   カテゴリID(0または未指定の場合は全カテゴリ対象)
	 * @param bpmMin       BPM下限(未指定の場合は下限指定なし)
	 * @param bpmMax       BPM上限(未指定の場合は上限指定なし)
	 * @param keySignature キー(調)(未指定または空文字の場合は指定なし)
	 * @param sortType     表示順(1:新着順、2:売れ筋順、3:ダウンロード数順、4:価格順、5:BPM順)
	 * @param model        Viewとの値受渡し
	 * @return "client/item/list" 商品一覧画面
	 */
	@RequestMapping(path = "/client/item/list", method = { RequestMethod.GET })
	public String list(
			@RequestParam(required = false, defaultValue = "0") Integer categoryId,
			@RequestParam(required = false) Integer bpmMin,
			@RequestParam(required = false) Integer bpmMax,
			@RequestParam(required = false) String keySignature,
			@RequestParam(required = false, defaultValue = "1") Integer sortType,
			Model model) {

		// カテゴリID「0」は「絞り込みなし」を表すセンチネル値のため、クエリに渡す際はnullに変換する
		Integer categoryCondition = (categoryId == null || categoryId == 0) ? null : categoryId;

		// BPM下限・上限が逆に入力された場合は入れ替えて解釈する
		if (bpmMin != null && bpmMax != null && bpmMin > bpmMax) {
			Integer tmp = bpmMin;
			bpmMin = bpmMax;
			bpmMax = tmp;
		}

		// キー(調)は未選択時に空文字が渡されるため、「絞り込みなし」を表すnullに変換する
		String keyCondition = (keySignature == null || keySignature.isEmpty()) ? null : keySignature;

		// 削除されてない商品を、カテゴリ・BPM範囲・キー(指定時のみ)で絞り込み、新しい順で全件取得(Page型で返ってくる)
		Page<Product> productPage = productRepository.findByDeleteFlagAndFiltersOrderByInsertDateDescPage(
				Constant.NOT_DELETED, categoryCondition, bpmMin, bpmMax, keyCondition, Pageable.unpaged());

		// Page型から、中身のListを取り出す
		List<Product> productList = new ArrayList<>(productPage.getContent());

		// 新着4商品(新着順での上位4件)の商品IDを、並び替え前(新しい順)のリストから特定しておく
		// (どの表示順で見ていてもNEW!バッジが同じ4商品に付くようにするため)
		Set<Integer> newItemIds = new HashSet<>();
		for (int i = 0; i < productList.size() && i < NEW_ITEM_COUNT; i++) {
			newItemIds.add(productList.get(i).getId());
		}
		// ログイン中の会員が、どの商品をお気に入りに入れているか、まとめて取得しておく
		Set<Integer> favoriteProductIds = new HashSet<>();
		UserBean userBean = (UserBean)session.getAttribute("user");
		if (userBean != null) {
			User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
			if (user !=null) {
				for (Favorite favorite : favoriteRepository.findByUser(user)) {
					favoriteProductIds.add(favorite.getProduct().getId());
				}
			}
		}

		if (sortType != null && sortType == 2) {
			// 売れ筋順(注文された数が多い順、同数の場合は新着順を維持)に並び替え
			Map<Integer, Long> orderCountMap = new HashMap<>();
			for (Object[] row : orderItemRepository.countByProductGroupByProductId()) {
				orderCountMap.put((Integer) row[0], (Long) row[1]);
			}
			productList.sort((a, b) -> {
				long countA = orderCountMap.getOrDefault(a.getId(), 0L);
				long countB = orderCountMap.getOrDefault(b.getId(), 0L);
				return Long.compare(countB, countA);
			});
		} else if (sortType != null && sortType == 3) {
			// ダウンロード数順(多い順、同数の場合は新着順を維持)に並び替え
			productList.sort((a, b) -> {
				int countA = a.getDownloadCount() != null ? a.getDownloadCount() : 0;
				int countB = b.getDownloadCount() != null ? b.getDownloadCount() : 0;
				return Integer.compare(countB, countA);
			});
		} else if (sortType != null && sortType == 4) {
			// 価格順(安い順、同額の場合は新着順を維持)に並び替え
			productList.sort((a, b) -> Integer.compare(a.getPrice(), b.getPrice()));
		} else if (sortType != null && sortType == 5) {
			// BPM順(小さい順、未設定は末尾、同値の場合は新着順を維持)に並び替え
			productList.sort((a, b) -> {
				Integer bpmA = a.getBpm();
				Integer bpmB = b.getBpm();
				if (bpmA == null && bpmB == null) return 0;
				if (bpmA == null) return 1;
				if (bpmB == null) return -1;
				return Integer.compare(bpmA, bpmB);
			});
		}

		// エンティティのリストをBeanのリストに変換
		List<ProductBean> productBeanList = beanTools.copyEntityListToProductBeanList(productList);

		// 新着4商品にNEW!バッジ用のフラグを立てる
		for (ProductBean productBean : productBeanList) {
			productBean.setNewItem(newItemIds.contains(productBean.getId()));
			productBean.setIsFavorite(favoriteProductIds.contains(productBean.getId()));
		}

		// Viewに渡す(絞り込み条件は、検索フォームの選択状態維持・並び替えリンクへの引き継ぎに利用)
		model.addAttribute("items", productBeanList);
		model.addAttribute("sortType", sortType);
		model.addAttribute("categoryId", categoryId);
		model.addAttribute("bpmMin", bpmMin);
		model.addAttribute("bpmMax", bpmMax);
		model.addAttribute("keySignature", keyCondition);

		return "client/item/list";
	}

	/**
	 * 商品詳細画面 表示処理
	 *
	 * @param id 商品ID
	 * @param model Viewとの値受渡し
	 * @return "client/item/detail" 商品詳細画面 表示
	 */
	@RequestMapping(path = "/client/item/detail/{id}", method = { RequestMethod.GET, RequestMethod.POST })
	public String showItem(@PathVariable Integer id, Model model) {

		// 対象の商品情報を取得
		Product item = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// Productエンティティの各フィールドの値をProductBeanにコピー
		ProductBean itemBean = beanTools.copyEntityToProductBean(item);

		// 商品情報をViewへ渡す
		model.addAttribute("item", itemBean);

		// 試聴音源の再生用URLを生成してViewへ渡す(ローカル環境ではローカルパス、AWS環境では有効期限付きの署名付きURL)
		model.addAttribute("trialSoundUrl", uploadFileService.getPlaybackUrl(itemBean.getTrialSound()));

		// この商品と同じカテゴリに属する商品を、新しい順に取得(自分自身は除外、関連商品表示で利用)
		List<ProductBean> relatedItemBeanList = new ArrayList<>();
		List<Integer> categoryIds = itemBean.getCategoryIds();
		if (categoryIds != null && !categoryIds.isEmpty()) {
			Page<Product> relatedItemPage = productRepository.findRelatedProducts(
					Constant.NOT_DELETED, item.getId(), categoryIds, PageRequest.of(0, RELATED_ITEM_LIMIT));
			relatedItemBeanList = beanTools.copyEntityListToProductBeanList(relatedItemPage.getContent());
		}
		model.addAttribute("relatedItems", relatedItemBeanList);

		// ログイン中の会員が、この商品をお気に入り登録済みかどうかを判定
		UserBean userBean = (UserBean) session.getAttribute("user");
		boolean isFavorite = false;
		if (userBean != null) {
			User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
			if (user != null) {
				Favorite favorite = favoriteRepository.findByUserAndProduct(user, item);
				isFavorite = favorite != null;
			}
		}
		model.addAttribute("loggedIn", userBean != null);
		model.addAttribute("isFavorite", isFavorite);

		return "client/item/detail";
	}
}
