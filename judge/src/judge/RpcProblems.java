package judge;

final class RpcProblems {
    private RpcProblems() { }

    static Registry find(String id) {
        return switch (id) {
            case "rmi-rmibyteservice-phan-tu-xuat-hien-it-lan-nhat" -> new Registry(id, "rmi-byte", 1099, new LeastFrequentByte(), null);
            case "rmi-rmibyteservice-phan-tu-xuat-hien-nhieu-lan-nhat" -> new Registry(id, "rmi-byte", 1099, new MostFrequentByte(), null);
            case "rmi-rmibyteservice-giai-ma" -> new Registry(id, "rmi-byte", 1099, new DecodeRmiBase64(), null);
            case "rmi-rmibyteservice-ma-hoa-hexa" -> new Registry(id, "rmi-byte", 1099, new EncodeRmiHex(), null);
            case "rmi-rmibyteservice-sap-xep-chan-le" -> new Registry(id, "rmi-byte", 1099, new PartitionRmiByte(), null);
            case "rmi-rmibyteservice-nen-rle" -> new Registry(id, "rmi-byte", 1099, new CompressRmiRle(), null);
            case "rmi-rmibyteservice-chuyen-doi-he-bat-phan" -> new Registry(id, "rmi-byte", 1099, new OctalSpec(), null);
            case "rmi-rmibyteservice-phep-xor-2" -> new Registry(id, "rmi-byte", 1099, new XorRmiByte(), null);
            case "rmi-rmibyteservice-ma-hoa-caesar-2" -> new Registry(id, "rmi-byte", 1099, new CaesarRmiByte(), null);
            case "rmi-rmibyteservice-phan-tu-lon-thu-k" -> new Registry(id, "rmi-byte", 1099, new KthLargestRmiByte(), null);
            case "rmi-rmicharacterservice-dem-so-lan-xuat-hien-1" -> new Registry(id, "rmi-character", 1099, new FrequencySpec(), null);
            case "rmi-rmicharacterservice-xu-ly-xau-ky-tu" -> new Registry(id, "rmi-character", 1099, new JsonParitySpec(), null);
            case "rmi-rmicharacterservice-phep-xor-1" -> new Registry(id, "rmi-character", 1099, new CharacterXorSpec(), null);
            case "rmi-rmicharacterservice-dem-so-lan-xuat-hien-2" -> new Registry(id, "rmi-character", 1099, new JsonFrequencySpec(), null);
            case "rmi-rmicharacterservice-chuyen-doi-la-ma-thap-phan" -> new Registry(id, "rmi-character", 1099, new RomanToDecimalSpec(), null);
            case "rmi-rmicharacterservice-chuyen-doi-thap-phan-la-ma" -> new Registry(id, "rmi-character", 1099, new DecimalToRomanSpec(), null);
            case "rmi-rmicharacterservice-ma-hoa-vigenere" -> new Registry(id, "rmi-character", 1099, new VigenereSpec(), null);
            case "rmi-rmicharacterservice-ma-hoa-caesar-1" -> new Registry(id, "rmi-character", 1099, new DecryptCaesarSpec(), null);
            case "rmi-rmicharacterservice-ma-hoa-base64" -> new Registry(id, "rmi-character", 1099, new EncodeBase64Spec(), null);
            case "rmi-rmicharacterservice-ma-hoa-url" -> new Registry(id, "rmi-character", 1099, new EncodeUrlSpec(), null);
            case "rmi-rmidataservice-phan-tu-lon-thu-k" -> new Registry(id, "rmi-data", 1099, new RankSpec(), null);
            case "rmi-rmidataservice-bo-ba-so-pytago" -> new Registry(id, "rmi-data", 1099, new PythagoreanTriples(), null);
            case "rmi-rmidataservice-hoan-vi-ke-tiep" -> new Registry(id, "rmi-data", 1099, new NextPermutation(), null);
            case "rmi-rmidataservice-doi-tien" -> new Registry(id, "rmi-data", 1099, new MinimumCoins(), null);
            case "rmi-rmidataservice-liet-ke-so-nguyen-to" -> new Registry(id, "rmi-data", 1099, new ListPrimes(), null);
            case "rmi-rmidataservice-phuong-sai-do-lech-chuan" -> new Registry(id, "rmi-data", 1099, new PopulationVariance(), null);
            case "rmi-rmidataservice-liet-ke-so-doi-xung" -> new Registry(id, "rmi-data", 1099, new ListPalindromes(), null);
            case "rmi-rmidataservice-phan-tich-ra-thua-so-nguyen-to" -> new Registry(id, "rmi-data", 1099, new PrimeFactors(), null);
            case "rmi-rmidataservice-liet-ke-so-chinh-phuong" -> new Registry(id, "rmi-data", 1099, new ListPositiveSquares(), null);
            case "rmi-rmidataservice-sinh-to-hop" -> new Registry(id, "rmi-data", 1099, new ListCombinations(), null);
            case "rmi-data-jnp-1921" -> new Registry(id, "rmi-data", 1099, new LocalPeakPositions(), null);
            case "rmi-data-jnp-1922" -> new Registry(id, "rmi-data", 1099, new ExternalRmiStatistics(), null);
            case "rmi-object-jnp-1941" -> new Registry(id, "rmi-object", 1099, new ExternalRmiTicket(), RMI.TicketSla.class);
            case "rmi-rmiobjectservice-san-pham-1" -> new Registry(id, "rmi-object", 1099, new RmiProductSpec(), RMI.Product.class);
            case "rmi-rmiobjectservice-bai-toan-quan-ly-he-thong-thuong-mai-dien-tu" -> new Registry(id, "rmi-object", 1099, new RmiOrderSpec(), RMI.Order.class);
            case "rmi-rmiobjectservice-bai-toan-quan-ly-nhan-vien" -> new Registry(id, "rmi-object", 1099, new RmiEmployeeSpec(), RMI.Employee.class);
            case "rmi-rmiobjectservice-bai-toan-quan-ly-sinh-vien" -> new Registry(id, "rmi-object", 1099, new RmiStudentSpec(), RMI.Student.class);
            case "rmi-rmiobjectservice-bai-toan-quan-ly-thu-vien-1" -> new Registry(id, "rmi-object", 1099, new RmiBookSpec(), RMI.Book.class);
            case "rmi-rmiobjectservice-bai-toan-quan-ly-thu-vien-2" -> new Registry(id, "rmi-object", 1099, new RmiBookXSpec(), RMI.BookX.class);
            case "rmi-rmiobjectservice-quan-ly-ve-su-kien" -> new Registry(id, "rmi-object", 1099, new RmiTicketSpec(), RMI.Ticket.class);
            case "rmi-rmiobjectservice-san-pham-2" -> new Registry(id, "rmi-object", 1099, new RmiProductXSpec(), RMI.ProductX.class);
            case "rmi-rmiobjectservice-to-chuc-su-kien" -> new Registry(id, "rmi-object", 1099, new RmiEventSpec(), RMI.Event.class);
            case "ws-dataservice-phan-tu-lon-thu-k-va-nho-thu-k" -> new Registry(id, "ws-data", 8080, new SoapRankSpec(), null);
            case "ws-dataservice-phan-tich-ra-thua-so-nguyen-to" -> new Registry(id, "ws-data", 8080, SoapDataSpec.FACTORS, null);
            case "ws-dataservice-dem-so-lan-xuat-hien" -> new Registry(id, "ws-data", 8080, SoapDataSpec.FREQUENCIES, null);
            case "ws-dataservice-liet-ke-cac-uoc-so-cua-mot-so-tu-nhien" -> new Registry(id, "ws-data", 8080, SoapDataSpec.DIVISORS, null);
            case "ws-dataservice-tim-so-lon-nhat" -> new Registry(id, "ws-data", 8080, SoapDataSpec.LARGEST, null);
            case "ws-dataservice-chuyen-doi-so-thap-phan-sang-phan-so" -> new Registry(id, "ws-data", 8080, SoapDataSpec.FRACTION, null);
            case "ws-dataservice-chuyen-doi-thap-phan-sang-nhi-phan" -> new Registry(id, "ws-data", 8080, SoapDataSpec.BINARY, null);
            case "ws-dataservice-he-co-so-8-va-16" -> new Registry(id, "ws-data", 8080, SoapDataSpec.OCTAL_HEX, null);
            case "ws-dataservice-loai-bo-so-trung-nhau" -> new Registry(id, "ws-data", 8080, SoapDataSpec.DISTINCT, null);
            case "ws-dataservice-tong-cac-so-trong-mang" -> new Registry(id, "ws-data", 8080, SoapDataSpec.SUM, null);
            case "ws-dataservice-sap-xep-chan-le" -> new Registry(id, "ws-data", 8080, SoapDataSpec.PARITY, null);
            case "ws-data-jnp-1411" -> new Registry(id, "ws-data", 2221, SoapDataSpec.SUM, null);
            case "ws-data-jnp-961" -> new Registry(id, "ws-data", 2221, SoapDataSpec.LARGEST, null);
            case "ws-characterservice-sap-xep-chuoi-theo-so-nguyen-am" -> new Registry(id, "ws-character", 8080, new SoapVowelsSpec(), null);
            case "ws-characterservice-sap-xep-chuoi-theo-do-dai-chuoi" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.LENGTH, null);
            case "ws-characterservice-tu-dai-nhat-va-tu-ngan-nhat" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.TEXT_EXTREMES, null);
            case "ws-characterservice-chuan-hoa-chuoi" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.CASES, null);
            case "ws-characterservice-loc-ky-tu" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.LETTERS, null);
            case "ws-characterservice-tu-dai-nhat-va-tu-ngan-nhat-2" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.ARRAY_EXTREMES, null);
            case "ws-characterservice-nhom-cac-tu-theo-cung-so-nguyen-am" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.GROUP_VOWELS, null);
            case "ws-characterservice-xoay-vong-ky-tu" -> new Registry(id, "ws-character", 8080, SoapCharacterSpec.ROTATE_SIZE, null);
            case "ws-character-jnp-1422" -> new Registry(id, "ws-character", 2221, SoapCharacterSpec.ROTATE_ASCII, null);
            case "ws-character-jnp-1428" -> new Registry(id, "ws-character", 2221, SoapCharacterSpec.GROUP_VOWELS, null);
            case "ws-objectservice-bai-toan-quan-ly-sinh-vien" -> new Registry(id, "ws-object", 8080, new SoapTopStudentPerSubject(), null);
            case "ws-objectservice-bai-toan-phan-loai-hoc-luc-sinh-vien" -> new Registry(id, "ws-object", 8080, new SoapStudentGroupsAD(), null);
            case "ws-objectservice-bai-toan-quan-ly-nhan-vien" -> new Registry(id, "ws-object", 8080, new SoapEmployeeSeniority(), null);
            case "ws-object-jnp-1433" -> new Registry(id, "ws-object", 2221, new SoapEmployeeSeniority2221(), null);
            case "ws-objectservice-bai-toan-quan-ly-khach-hang-khong-hoat-dong" -> new Registry(id, "ws-object", 8080, new SoapInactiveCustomers(), null);
            case "ws-objectservice-bai-toan-quan-ly-don-hang" -> new Registry(id, "ws-object", 8080, new SoapPriorityOrders(), null);
            case "ws-objectservice-bai-toan-quan-ly-du-an" -> new Registry(id, "ws-object", 8080, new SoapNearlyDoneProjects(), null);
            case "ws-objectservice-bai-toan-quan-ly-khach-hang-theo-dia-diem" -> new Registry(id, "ws-object", 8080, new SoapPotentialCustomers(), null);
            case "ws-object-jnp-1439" -> new Registry(id, "ws-object", 2221, new SoapPotentialCustomers2221(), null);
            case "ws-objectservice-bai-toan-quan-ly-don-hang-2" -> new Registry(id, "ws-object", 8080, new SoapTopCustomerOrders(), null);
            case "ws-objectservice-bai-toan-quan-ly-nhan-vien-2" -> new Registry(id, "ws-object", 8080, new SoapWorkingDays(), null);
            case "ws-objectservice-bai-toan-quan-ly-san-pham" -> new Registry(id, "ws-object", 8080, new SoapProductSpec(), null);
            default -> throw new IllegalArgumentException();
        };
    }
}
