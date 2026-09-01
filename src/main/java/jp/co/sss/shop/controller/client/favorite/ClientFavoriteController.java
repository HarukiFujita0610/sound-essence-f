package jp.co.sss.shop.controller.client.favorite;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.co.sss.shop.bean.FavoriteBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Favorite;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.FavoriteRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * お気に入り機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientFavoriteController {

	/**
	 * お気に入り情報　リポジトリ
	 */
	@Autowired
	FavoriteRepository favoriteRepository;

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ProductRepository productRepository;

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * Entity、Form、Bean間のデータ生成、コピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * ログイン中に使用できるクイックお気に入り機能（Ajax処理）
	 * 
	 * @param id 商品ID
	 * @return お気に入り状態を含む結果
	 */
	@ResponseBody //データそのものを返してね
	@RequestMapping(path = "/client/favorite/toggle" , method = RequestMethod.POST)
	public Map<String, Object> toggleFavorite(@RequestParam Integer id) {

		Map<String, Object> result = new HashMap<>();

		//セッションから会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			result.put("success", false);
			result.put("message","ログインが必要です");
			return result;
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if(user == null) {
			result.put("success", false);
			result.put("message","ログインが必要です");
			return result;
		}

		//対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null) {
			result.put("success", false);
			result.put("message", "商品が見つかりません");
			return result;
		}

		//すでにお気に入りかどうかで処理を切り替える
		Favorite favorite = favoriteRepository.findByUserAndProduct(user, product);
		boolean isFavorite;
		if (favorite == null) {
			//未登録の場合：新規登録
			favorite = new Favorite();
			favorite.setUser(user);
			favorite.setProduct(product);
			favoriteRepository.save(favorite);
			isFavorite = true;
		} else {
			//登録済みの場合：削除
			favoriteRepository.delete(favorite);
			isFavorite = false;
		}

		result.put("success", true);
		result.put("isFavorite", isFavorite);
		return result;
	}

	/**
	 * ログイン中の会員のお気に入りに、指定した商品を追加する処理
	 *
	 * @param id 商品ID
	 * @return "redirect:/client/item/detail/{id}" 商品詳細画面 表示処理
	 */
	@RequestMapping(path = "/client/favorite/add", method = RequestMethod.POST)
	public String addFavorite(@RequestParam Integer id) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// 追加対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 既にお気に入り登録済みでなければ、新規登録する(二重登録防止)
		Favorite favorite = favoriteRepository.findByUserAndProduct(user, product);
		if (favorite == null) {
			favorite = new Favorite();
			favorite.setUser(user);
			favorite.setProduct(product);
			favoriteRepository.save(favorite);
		}

		return "redirect:/client/item/detail/" + id;
	}

	/**
	 * ログイン中の会員のお気に入りから、指定した商品を削除する処理
	 *
	 * @param id 商品ID
	 * @param redirect 遷移先の指定("list"の場合はお気に入り一覧画面へ、それ以外は商品詳細画面へ)
	 * @return 削除後の遷移先
	 */
	@RequestMapping(path = "/client/favorite/remove", method = RequestMethod.POST)
	public String removeFavorite(@RequestParam Integer id, @RequestParam(required = false) String redirect) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// 削除対象の商品情報を取得
		Product product = productRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);
		if (product == null) {
			return "redirect:/syserror";
		}

		// お気に入り登録があれば削除する(未登録の場合は何もしない)
		Favorite favorite = favoriteRepository.findByUserAndProduct(user, product);
		if (favorite != null) {
			favoriteRepository.delete(favorite);
		}

		if ("list".equals(redirect)) {
			// お気に入り一覧画面から削除した場合は、一覧画面へ戻る
			return "redirect:/client/favorite/list";
		}
		// 商品詳細画面から削除した場合は、商品詳細画面へ戻る
		return "redirect:/client/item/detail/" + id;
	}

	/**
	 * ログイン中の会員のお気に入りの中身を一覧表示する処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/favorite/list" お気に入り一覧画面　表示
	 */
	@RequestMapping(path = "/client/favorite/list", method = RequestMethod.GET)
	public String showFavorite(Model model) {

		// セッションからログイン中の会員情報を取得
		UserBean userBean = (UserBean) session.getAttribute("user");
		if (userBean == null) {
			// ログインしていない場合、エラー
			return "redirect:/syserror";
		}
		User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), Constant.NOT_DELETED);
		if (user == null) {
			return "redirect:/syserror";
		}

		// ログイン中の会員のお気に入りを取得
		List<Favorite> favoriteList = favoriteRepository.findByUser(user);

		// お気に入りエンティティのリストから、FavoriteBeanのリストを生成
		List<FavoriteBean> favoriteBeanList = beanTools.generateFavoriteBeanList(favoriteList);

		// Viewに渡す
		model.addAttribute("favorites", favoriteBeanList);

		return "client/favorite/list";
	}



}
