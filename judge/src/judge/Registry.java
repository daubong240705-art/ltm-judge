package judge;

import samples.*;

record Registry(String id, String variant, int port, ProblemSpec spec, Class<?> model) {
    static Registry find(String id, String version) {
        if (!version.equals("1")) throw new IllegalArgumentException();
        return switch (id) {
            case "tcp-2206-tong-cac-so-nguyen-to" -> new Registry(id, "tcp-byte", 2206, new PrimeSum(), null);
            case "tcp-2207-phep-toan-co-ban" -> new Registry(id, "tcp-data", 2207, new Arithmetic(), null);
            case "tcp-2208-hieu-cua-hai-tap-ky-tu" -> new Registry(id, "tcp-char", 2208, new Difference(), null);
            case "tcp-2209-san-pham-tinh-giam-gia-theo-gia" -> new Registry(id, "tcp-object", 2209, new Discount(), TCP.Product.class);
            case "udp-2207-tong-cac-chu-so" -> new Registry(id, "udp-text", 2207, new DigitSum(), null);
            case "udp-2209-san-pham" -> new Registry(id, "udp-object", 2209, new RestoreProduct(), UDP.Product.class);
            case "tcp-1604-luy-thua" -> new Registry(id, "tcp-byte", 1604, new LuyThua(), null);
            case "tcp-1604-tong-cac-so" -> new Registry(id, "tcp-byte", 1604, new TongCacSo(), null);
            case "tcp-2206-day-con-lien-tiep-tang-dai-nhat" -> new Registry(id, "tcp-byte", 2206, new DayConLienTiepTangDaiNhat(), null);
            case "tcp-2206-day-con-lien-tiep-khong-lap-dai-nhat" -> new Registry(id, "tcp-byte", 2206, new DayConLienTiepKhongLapDaiNhat(), null);
            case "tcp-2206-lon-thu-hai" -> new Registry(id, "tcp-byte", 2206, new LonThuHai(), null);
            case "tcp-2206-day-so-collatz" -> new Registry(id, "tcp-byte", 2206, new DaySoCollatz(), null);
            case "tcp-byte-jnp-1511" -> new Registry(id, "tcp-byte", 2206, new UnsignedByteChecksum(), null);
            case "tcp-byte-jnp-1811" -> new Registry(id, "tcp-byte", 2206, new PrimePositionChecksum(), null);
            case "tcp-byte-jnp-700" -> new Registry(id, "tcp-byte", 2206, new PipeSeparatedSum(), null);
            case "tcp-byte-jnp-704" -> new Registry(id, "tcp-byte", 2206, new LongestIncreasingSubsequence(), null);
            case "tcp-2206-sap-xep-chan-le" -> new Registry(id, "tcp-byte", 2206, new SapXepChanLe(), null);
            case "tcp-2206-khoang-cach-nho-nhat" -> new Registry(id, "tcp-byte", 2206, new KhoangCachNhoNhat(), null);
            case "tcp-2206-tong-gap-doi-trung-binh" -> new Registry(id, "tcp-byte", 2206, new TongGapDoiTrungBinh(), null);
            case "tcp-2206-vi-tri-can-bang-tong" -> new Registry(id, "tcp-byte", 2206, new ViTriCanBangTong(), null);
            case "tcp-1605-ucln-bcnn" -> new Registry(id, "tcp-data", 1605, new Tcp1605UclnBcnn(), null);
            case "tcp-1605-tong-hieu-tich" -> new Registry(id, "tcp-data", 1605, new Tcp1605TongHieuTich(), null);
            case "tcp-2207-ma-hoa-caesar" -> new Registry(id, "tcp-data", 2207, new Tcp2207MaHoaCaesar(), null);
            case "tcp-2207-tung-xuc-xac" -> new Registry(id, "tcp-data", 2207, new Tcp2207TungXucXac(), null);
            case "tcp-2206-phuong-sai" -> new Registry(id, "tcp-data", 2206, new Tcp2206PhuongSai(), null);
            case "tcp-char-jnp-600" -> new Registry(id, "tcp-char", 2208, new ExternalEduDomains(), null);
            case "tcp-data-jnp-800" -> new Registry(id, "tcp-data", 2207, new ExternalSumProduct(), null);
            case "tcp-807-doi-chieu-va-bien-thien" -> new Registry(id, "tcp-data", 2207, new Tcp807DoiChieuVaBienThien(), null);
            case "tcp-2207-dao-nguoc-doan-dai-k" -> new Registry(id, "tcp-data", 2207, new Tcp2207DaoNguocDoanDaiK(), null);
            case "tcp-2207-he-co-so-8-va-16" -> new Registry(id, "tcp-data", 2207, new Tcp2207HeCoSo8Va16(), null);
            case "tcp-2207-he-co-so-2-va-16" -> new Registry(id, "tcp-data", 2207, new Tcp2207HeCoSo2Va16(), null);
            case "tcp-2207-he-co-so-2" -> new Registry(id, "tcp-data", 2207, new Tcp2207HeCoSo2(), null);
            case "tcp-1606-loai-bo-nguyen-am" -> new Registry(id, "tcp-char", 1606, new Tcp1606LoaiBoNguyenAm(), null);
            case "tcp-1606-ten-mien-dung" -> new Registry(id, "tcp-char", 1606, new Tcp1606TenMienDung(), null);
            case "tcp-2208-loc-ky-tu" -> new Registry(id, "tcp-char", 2208, new Tcp2208LocKyTu(), null);
            case "tcp-2208-sap-xep-chuoi" -> new Registry(id, "tcp-char", 2208, new Tcp2208SapXepChuoi(), null);
            case "tcp-2208-dem-so-lan-xuat-hien" -> new Registry(id, "tcp-char", 2208, new Tcp2208DemSoLanXuatHien(), null);
            case "tcp-2208-tim-tu-dai-nhat" -> new Registry(id, "tcp-char", 2208, new Tcp2208TimTuDaiNhat(), null);
            case "tcp-2208-loc-ky-tu-thanh-hai-chuoi" -> new Registry(id, "tcp-char", 2208, new Tcp2208LocKyTuThanhHaiChuoi(), null);
            case "tcp-2208-sap-xep-theo-do-dai" -> new Registry(id, "tcp-char", 2208, new Tcp2208SapXepTheoDoDai(), null);
            case "tcp-2208-nen-rle" -> new Registry(id, "tcp-char", 2208, new Tcp2208NenRle(), null);
            case "tcp-2209-san-pham-khoi-phuc-ten-va-so-luong" -> new Registry(id, "tcp-object", 2209, new Tcp2209SanPhamKhoiPhucTenVaSoLuong(), TCP.Product917.class);
            case "tcp-2209-khach-hang" -> new Registry(id, "tcp-object", 2209, new Tcp2209KhachHang(), TCP.Customer918.class);
            case "tcp-2209-sinh-vien" -> new Registry(id, "tcp-object", 2209, new Tcp2209SinhVien(), TCP.Student.class);
            case "tcp-809-dia-chi-khach-hang" -> new Registry(id, "tcp-object", 2209, new Tcp809DiaChiKhachHang(), TCP.Address.class);
            case "udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat" -> new Registry(id, "udp-text", 2207, new Udp2207GiaTriNhoNhatGiaTriLonNhat(), null);
            case "udp-2208-chuan-hoa-xau-ky-tu" -> new Registry(id, "udp-text", 2208, new Udp2208ChuanHoaXauKyTu(), null);
            case "udp-2207-nho-thu-hai-va-lon-thu-2" -> new Registry(id, "udp-text", 2207, new Udp2207NhoThuHaiVaLonThu2(), null);
            case "udp-2207-tim-so-con-thieu" -> new Registry(id, "udp-text", 2207, new Udp2207TimSoConThieu(), null);
            case "udp-2208-dem-so-lan-xuat-hien" -> new Registry(id, "udp-text", 2208, new Udp2208DemSoLanXuatHien(), null);
            case "udp-2208-loc-ky-tu" -> new Registry(id, "udp-text", 2208, new Udp2208LocKyTu(), null);
            case "udp-2207-ma-hoa-caesar" -> new Registry(id, "udp-text", 2207, new Udp2207MaHoaCaesar(), null);
            case "udp-2208-ky-tu-xuat-hien-nhieu-lan-nhat" -> new Registry(id, "udp-text", 2208, new Udp2208KyTuXuatHienNhieuLanNhat(), null);
            case "udp-2208-hieu-cua-hai-tap-ky-tu" -> new Registry(id, "udp-text", 2208, new Udp2208HieuCuaHaiTapKyTu(), null);
            case "udp-2207-liet-ke-so-nguyen-to" -> new Registry(id, "udp-text", 2207, new Udp2207LietKeSoNguyenTo(), null);
            case "udp-2207-tong-hai-so-nguyen-lon" -> new Registry(id, "udp-text", 2207, new Udp2207TongHaiSoNguyenLon(), null);
            case "udp-2208-sap-xep-theo-tu-dien-nguoc" -> new Registry(id, "udp-text", 2208, new Udp2208SapXepTheoTuDienNguoc(), null);
            case "udp-2207-phan-tu-lon-nhat-cua-day-con" -> new Registry(id, "udp-text", 2207, new Udp2207PhanTuLonNhatCuaDayCon(), null);
            case "udp-2207-sap-xep-theo-vi-tri-ban-dau" -> new Registry(id, "udp-text", 2207, new Udp2207SapXepTheoViTriBanDau(), null);
            case "udp-2208-tong-hai-so-nhi-phan" -> new Registry(id, "udp-text", 2208, new Udp2208TongHaiSoNhiPhan(), null);
            case "udp-2209-khach-hang" -> new Registry(id, "udp-object", 2209, new Udp2209KhachHang(), UDP.Customer.class);
            case "udp-2209-bai-toan-quan-ly-sinh-vien" -> new Registry(id, "udp-object", 2209, new Udp2209BaiToanQuanLySinhVien(), UDP.Student.class);
            case "udp-2209-chuan-hoa-thong-tin-sach" -> new Registry(id, "udp-object", 2209, new Udp2209ChuanHoaThongTinSach(), UDP.Book.class);
            case "udp-2209-quan-ly-thong-tin-nhan-vien" -> new Registry(id, "udp-object", 2209, new Udp2209QuanLyThongTinNhanVien(), UDP.Employee.class);
            default -> RpcProblems.find(id);
        };
    }
}
