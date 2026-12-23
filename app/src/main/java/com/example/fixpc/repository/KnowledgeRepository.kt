package com.example.fixpc.repository

import com.example.fixpc.model.Category
import com.example.fixpc.model.DiagnosisStep
import com.example.fixpc.model.Problem

class KnowledgeRepository {

    fun getCategories(): List<Category> {
        return listOf(
            Category("c1", "Интернет и сеть", "Проблемы с Wi-Fi, кабелем, пингом и доступом", "ic_network"),
            Category("c2", "Производительность", "Тормоза, зависания, вылеты и забитый диск C:", "ic_performance"),
            Category("c3", "Запуск Windows", "Синий экран (BSOD), черные экраны, проблемы питания", "ic_startup"),
            Category("c4", "Звук и микрофон", "Нет звука, треск, глухой микрофон, HDMI", "ic_sound"),
            Category("c5", "Перегрев и шум", "Гул кулеров, высокие температуры, выключения", "ic_temperature")
        )
    }

    fun getProblemsByCategory(categoryId: String): List<Problem> {
        return getAllProblems().filter { it.categoryId == categoryId }
    }

    fun getProblemById(id: String): Problem? {
        return getAllProblems().find { it.id == id }
    }

    fun searchProblems(query: String): List<Problem> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        return getAllProblems().filter { 
            it.title.lowercase().contains(q) || 
            it.description.lowercase().contains(q) ||
            it.causes.any { cause -> cause.lowercase().contains(q) }
        }
    }

    private fun getAllProblems(): List<Problem> {
        return listOf(
            // === КАТЕГОРИЯ 1: ИНТЕРНЕТ И СЕТЬ ===
            Problem(
                id = "p1",
                title = "Пропал интернет (Wi-Fi / Кабель)",
                categoryId = "c1",
                description = "Компьютер не открывает сайты, хотя кабель вставлен или Wi-Fi подключен.",
                causes = listOf("Отключен кабель", "Сбой роутера", "Проблемы у провайдера", "Сбились настройки DNS"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Подключен ли сетевой кабель или Wi-Fi?", "s2", "end_connect_network", "s2", "Проверьте значок сети в трее Windows."),
                    DiagnosisStep("s2", "Работает ли интернет на телефоне через тот же Wi-Fi?", "s4", "s3", "s3", "Это поможет понять, проблема в ПК или в роутере/провайдере."),
                    DiagnosisStep("s3", "Помогла ли перезагрузка роутера?", "end_resolved", "end_provider", "end_provider", "Выключите роутер из розетки на 15 секунд."),
                    DiagnosisStep("s4", "Помогла ли перезагрузка компьютера?", "end_resolved", "end_dns", "end_dns", "Перезагрузите ОС для сброса кеша сетевого адаптера.")
                ),
                solutions = listOf("Плотно вставьте кабель в разъем RJ-45.", "Перезагрузите роутер.", "Выполните сброс сети: ipconfig /flushdns.", "Укажите DNS 8.8.8.8 в свойствах IPv4.")
            ),
            Problem(
                id = "p1_ping",
                title = "Высокий пинг и скачки задержки в онлайн-играх",
                categoryId = "c1",
                description = "В играх поднимается пинг до 200+ мс, появляются лаги и потеря пакетов (Packet Loss).",
                causes = listOf("Фоновые загрузки в Windows/Steam", "Слаб сигнал Wi-Fi", "Загружен роутер другими устройствами", "Проблемы маршрутизации провайдера"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Подключен ли ПК по Wi-Fi, а не по проводу?", "s2", "s3", "s2", "Wi-Fi подвержен помехам от соседних сетей и микроволновок."),
                    DiagnosisStep("s2", "Есть ли возможность подключить ПК напрямую кабелем LAN?", "end_use_cable", "s3", "s3", "Проводное подключение убирает 99% скачков пинга."),
                    DiagnosisStep("s3", "Качают ли другие устройства или Torrent в домашней сети?", "end_stop_downloads", "end_dns", "end_dns", "Проверьте автозагрузки и программы обновлений.")
                ),
                solutions = listOf("Используйте кабельное LAN-подключение вместо Wi-Fi.", "Отключите Torrent и фоновые обновления Steam/Windows.", "Включите режим QoS в настройках роутера.")
            ),
            Problem(
                id = "p1_dns",
                title = "Не открываются сайты (Ошибка DNS_PROBE_FINISHED_NXDOMAIN)",
                categoryId = "c1",
                description = "Браузер пишет, что не удается найти DNS-адрес сервера.",
                causes = listOf("Сбой кеша DNS", "Сбой DNS-серверов провайдера", "Вирусы подменили файл hosts", "Включен сбойный VPN"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Включен ли у вас VPN или сторонний прокси?", "end_disable_vpn", "s2", "s2", "Отключите все расширения и программы VPN."),
                    DiagnosisStep("s2", "Помог ли сброс кеша DNS через командную строку?", "end_resolved", "end_google_dns", "end_google_dns", "Введите ipconfig /flushdns в cmd.")
                ),
                solutions = listOf("Запустите cmd от имени админа и введите: ipconfig /flushdns.", "Пропишите публичные DNS Google: 8.8.8.8 и 8.8.4.4.", "Проверьте файл C:\\Windows\\System32\\drivers\\etc\\hosts.")
            ),
            Problem(
                id = "p1_no_access",
                title = "Сеть подключена, но написано 'Без доступа к Интернету'",
                categoryId = "c1",
                description = "Значок сети показывает желтый треугольник или глобус без интернета.",
                causes = listOf("Не выдался IP-адрес по DHCP", "Задолженность у провайдера", "Сбился драйвер сетевой карты"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Заходит ли в настройки роутера (192.168.1.1 или 192.168.0.1)?", "s2", "end_net_reset", "s2", "Откройте браузер и введите IP-адрес роутера."),
                    DiagnosisStep("s2", "Горит ли индикатор WAN (Интернет) на роутере?", "end_net_reset", "end_provider", "end_provider", "Проверьте лампочку на корпусе роутера.")
                ),
                solutions = listOf("Сбросьте сетевой стек: netsh winsock reset.", "Перезагрузите роутер.", "Позвоните в техподдержку провайдера.")
            ),
            Problem(
                id = "p1_wifi_disconnect",
                title = "Часто отключается Wi-Fi на ПК или ноутбуке",
                categoryId = "c1",
                description = "Беспроводное соединение сбрасывается каждые 10-30 минут.",
                causes = listOf("Режим энергосбережения отключает модуль", "Устаревший драйвер Wi-Fi", "Перегрев Wi-Fi адаптера"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Включен ли режим энергосбережения в свойствах Wi-Fi адаптера?", "end_disable_power_save", "s2", "s2", "Откройте Диспетчер устройств -> Сетевые адаптеры."),
                    DiagnosisStep("s2", "Обновляли ли вы драйвер Wi-Fi с сайта производителя?", "end_update_wifi_driver", "end_disable_power_save", "end_disable_power_save", "Скачайте актуальный драйвер для вашей модели.")
                ),
                solutions = listOf("В Диспетчере устройств снимите галочку 'Разрешить отключение этого устройства для экономии энергии'.", "Обновите драйвер Wi-Fi модуля.")
            ),
            Problem(
                id = "p1_cable_unplugged",
                title = "Ошибка 'Сетевой кабель не подключен', хотя кабель вставлен",
                categoryId = "c1",
                description = "Индикаторы на сетевой карте не горят, Windows не видит провод.",
                causes = listOf("Поврежден коннектор RJ-45", "Загнулись контакты в порту", "Сгорела сетевая карта после грозы"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Горят ли светодиоды возле сетевого разъема на материнской плате?", "s2", "end_cable_damaged", "s2", "Посмотрите на заднюю панель ПК."),
                    DiagnosisStep("s2", "Отображается ли сетевая карта в Диспетчере устройств?", "end_cable_damaged", "end_nic_dead", "end_nic_dead", "Раздел 'Сетевые адаптеры'.")
                ),
                solutions = listOf("Пережмите кабель новым коннектором RJ-45.", "Попробуйте вставить кабель в другой порт роутера.", "Установите дискретную сетевую карту PCIe или USB-LAN.")
            ),

            // === КАТЕГОРИЯ 2: ПРОИЗВОДИТЕЛЬНОСТЬ ===
            Problem(
                id = "p2",
                title = "Компьютер сильно тормозит и долго открывает программы",
                categoryId = "c2",
                description = "Windows работает медленно, курсор зависает, папки открываются со сбоем.",
                causes = listOf("Недостаточно ОЗУ", "Забит HDD диск", "Мусор в автозагрузке", "Вирусы"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Проверяли ли вы систему на вирусы?", "s2", "end_virus", "s2", "Вирусы могут загружать систему под 100%."),
                    DiagnosisStep("s2", "Загружен ли диск на 100% в Диспетчере задач?", "end_high_usage", "s3", "s3", "Откройте Ctrl+Shift+Esc -> Производительность."),
                    DiagnosisStep("s3", "Свободно ли более 15% места на диске C:?", "end_ssd_upgrade", "end_disk_full", "end_disk_full", "Очистите диск от ненужных файлов.")
                ),
                solutions = listOf("Проверьте ПК антивирусом Malwarebytes.", "Отключите программы в Диспетчере задач (Автозагрузка).", "Установите SSD взамен старого HDD.")
            ),
            Problem(
                id = "p2_cpu_100",
                title = "Процессор или Диск загружен на 100% в Диспетчере задач",
                categoryId = "c2",
                description = "Система постоянно кулером шумит и зависает даже без запущенных игр.",
                causes = listOf("Майнер или майнинг-вирус", "Служба поиска Windows Search", "Зависло обновление Windows Update"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Закрывается ли Диспетчер задач сразу после открытия?", "end_virus_miner", "s2", "s2", "Майнеры часто прячутся при открытии Task Manager."),
                    DiagnosisStep("s2", "Грузит ли процессор процесс 'SysMain' или 'Windows Update'?", "end_disable_sysmain", "end_virus", "end_virus", "Отключите службу SysMain в службах.")
                ),
                solutions = listOf("Проверьте систему утилитой KVRT или Dr.Web CureIt.", "Отключите службу SysMain (SuperFetch).", "Остановите службу Центр обновления Windows.")
            ),
            Problem(
                id = "p2_slow_boot",
                title = "Долгая загрузка Windows при включении ПК (2-5 минут)",
                categoryId = "c2",
                description = "После нажатия кнопки питания ПК долго висит на черном экране или значке загрузки.",
                causes = listOf("Windows установлена на медленный HDD", "Много программ в автозагрузке", "Битые сектора на диске"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Установлена ли Windows на жесткий диск (HDD), а не SSD?", "end_ssd_upgrade", "s2", "s2", "SSD ускоряет запуск Windows до 10-15 секунд."),
                    DiagnosisStep("s2", "Отключали ли вы лишние автозагрузки в Диспетчере задач?", "end_clean_autostart", "end_clean_autostart", "end_clean_autostart", "Отключите Yandex, Torrent, Discord из автозапуска.")
                ),
                solutions = listOf("Перенесите систему на SSD накопитель.", "Очистите вкладку 'Автозагрузка' в Диспетчере задач.", "Включите быструю загрузку в настройках питания.")
            ),
            Problem(
                id = "p2_stutter_games",
                title = "Фризы и статтеры в играх при высоком показателе FPS",
                categoryId = "c2",
                description = "Кадров в секунду много, но игра постоянно микрозависает на долю секунды.",
                causes = listOf("Одноканальный режим ОЗУ (одна плашка)", "Игра установлена на медленный HDD", "Файл подкачки на медленном диске"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Установлена ли в ПК всего одна плашка оперативной памяти?", "end_dual_channel", "s2", "s2", "Двухканальный режим убирает микрофризы в играх."),
                    DiagnosisStep("s2", "Установлена ли игра на SSD диск?", "end_move_to_ssd", "end_dual_channel", "end_dual_channel", "Современные игры требуют высокой скорости чтения текстур.")
                ),
                solutions = listOf("Докупите вторую плашку ОЗУ для двухканального режима.", "Перенесите игру на SSD.", "Настройте файл подкачки на SSD.")
            ),
            Problem(
                id = "p2_disk_full",
                title = "Забился системный диск C: и заканчивается память",
                categoryId = "c2",
                description = "Полоска диска C: стала красной, Windows выдает предупреждения о нехватке места.",
                causes = listOf("Накопились временные файлы (temp)", "Кэш мессенджеров (Telegram/Discord)", "Старые точки восстановления"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Занимает ли папка Telegram / Discord много гигабайт?", "end_clean_temp", "s2", "s2", "Очистите кэш медиафайлов в настройках Telegram."),
                    DiagnosisStep("s2", "Запускали ли вы встроенную утилиту 'Очистка диска'?", "end_clean_temp", "end_clean_temp", "end_clean_temp", "Запустите cleanmgr в окне 'Выполнить'.")
                ),
                solutions = listOf("Запустите встроенную утилиту 'Очистка диска' от имени администратора.", "Очистите папку %temp%.", "Удалите кэш Telegram через настройки приложения.")
            ),
            Problem(
                id = "p2_apps_crash",
                title = "Программы и игры вылетают на рабочий стол без ошибки",
                categoryId = "c2",
                description = "При игре или работе приложение неожиданно закрывается без предупреждений.",
                causes = listOf("Нехватка виртуальной памяти (файла подкачки)", "Ошибки в ОЗУ", "Переразгон видеокарты/ОЗУ (XMP/EXPO)"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Отключен ли у вас файл подкачки Windows?", "end_enable_paging", "s2", "s2", "Многим играм требуется файл подкачки даже при 16/32 ГБ ОЗУ."),
                    DiagnosisStep("s2", "Включен ли XMP / EXPO профиль разгона оперативной памяти в BIOS?", "end_disable_xmp", "end_enable_paging", "end_enable_paging", "Сбросьте разгон памяти на стандартные 2133/2400 МГц.")
                ),
                solutions = listOf("Включите файл подкачки 'По выбору системы'.", "Проверьте ОЗУ через mdsched.exe.", "Отключите разгон видеокарты и памяти.")
            ),

            // === КАТЕГОРИЯ 3: ЗАПУСК WINDOWS И ПИТАНИЕ ===
            Problem(
                id = "p3",
                title = "Синий экран (BSOD) с ошибкой IRQL_NOT_LESS_OR_EQUAL",
                categoryId = "c3",
                description = "Windows вылетает в синий экран с грустным смайликом и перезагружается.",
                causes = listOf("Сбой драйвера", "Битая оперативная память", "Нестабильный разгон", "Аппаратный сбой"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Вылетает ли BSOD при запуске конкретной программы или игры?", "s2", "s3", "s2", "Помогает выявить сбойный драйвер."),
                    DiagnosisStep("s2", "Обновляли ли вы недавно драйверы видеокарты или чипсета?", "end_rollback_driver", "end_system_restore", "end_system_restore", "Откатите драйвер через Безопасный режим."),
                    DiagnosisStep("s3", "Проверяли ли вы ОЗУ утилитой MemTest86 или mdsched?", "end_system_restore", "end_ram_test", "end_ram_test", "Запустите проверку памяти.")
                ),
                solutions = listOf("Выполните откат системы к точке восстановления.", "Проверьте ОЗУ утилитой mdsched.exe.", "Проверьте целостность системы: sfc /scannow.")
            ),
            Problem(
                id = "p3_no_display",
                title = "ПК включается (гудят кулеры), но нет изображения на мониторе",
                categoryId = "c3",
                description = "Системный блок шумит и светится, но экран остается черным (No Signal).",
                causes = listOf("Окислились контакты оперативной памяти", "Кабель монитора вставлен в материнку вместо видеокарты", "Сбой BIOS", "Неисправна видеокарта"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Вставлен ли кабель монитора именно в видеокарту, а не в материнскую плату?", "s2", "end_plug_gpu", "s2", "Если в ПК есть видеокарта, вставляйте провод в нее."),
                    DiagnosisStep("s2", "Пробовали ли вы вытащить плашки ОЗУ и протирать их контакты ластиком?", "end_clear_cmos", "end_clean_ram", "end_clean_ram", "Окислы на контактах ОЗУ — частая причина черного экрана.")
                ),
                solutions = listOf("Подключите кабель в видеокарту (снизу), а не в материнку (сверху).", "Выньте плашки ОЗУ, протрите золотистые контакты ластиком и вставьте обратно.", "Сбросьте BIOS (выньте батарейку CR2032 на 5 минут).")
            ),
            Problem(
                id = "p3_no_power",
                title = "ПК вообще не реагирует на кнопку включения",
                categoryId = "c3",
                description = "Нажатие кнопки Power ничего не делает: вентиляторы не крутятся, лампочки не горят.",
                causes = listOf("Отключена кнопка на блоке питания", "Вышел из строя блок питания", "Неподключен кабель Power SW", "Сгорела материнская плата"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Включен ли тумблер (I/O) на задней панели блока питания?", "s2", "end_turn_psu_on", "s2", "Переключатель должен быть в положении 'I'."),
                    DiagnosisStep("s2", "Плотно ли вставлен кабель питания 220V в розетку и БП?", "end_check_psu", "end_check_psu", "end_check_psu", "Проверьте розетку и сетевой фильтр.")
                ),
                solutions = listOf("Включите тумблер I/O на БП сзади корпуса.", "Проверьте розетку и кабель питания.", "Проверьте блок питания (замените на заведомо рабочий).")
            ),
            Problem(
                id = "p3_auto_repair",
                title = "Бесконечное 'Автоматическое восстановление' при запуске",
                categoryId = "c3",
                description = "Windows зацикливается на синем экране 'Компьютер запущен некорректно'.",
                causes = listOf("Поврежден реестр ОС", "Сбой файловой системы после выключения света", "Поврежден загрузчик BCD"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Выключался ли ПК из розетки во время работы или обновления?", "end_fix_bcd", "s2", "s2", "Резкое отключение ломает структуру файлов."),
                    DiagnosisStep("s2", "Есть ли пункт 'Восстановление системы' в дополнительных параметрах?", "end_system_restore", "end_fix_bcd", "end_fix_bcd", "Восстановите точку сохранения.")
                ),
                solutions = listOf("Запустите точку восстановления через Дополнительные параметры.", "Восстановите загрузчик через cmd: bootrec /rebuildbcd.", "Переустановите Windows с сохранением файлов.")
            ),
            Problem(
                id = "p3_no_boot_device",
                title = "Ошибка 'Reboot and Select proper Boot device'",
                categoryId = "c3",
                description = "При включении ПК на черном экране появляется надпись о том, что не найден загрузочный диск.",
                causes = listOf("Сбился приоритет загрузки в BIOS", "Отшел кабель SATA/NVMe накопителя", "Умер жесткий диск/SSD"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Виден ли ваш SSD/HDD накопитель в BIOS?", "end_bios_boot_order", "end_check_sata_cable", "end_check_sata_cable", "Нажмите Del/F2 при запуске и проверьте список дисков."),
                    DiagnosisStep("s2", "Менялся ли режим загрузки UEFI / Legacy (CSM) в BIOS?", "end_bios_boot_order", "end_bios_boot_order", "end_bios_boot_order", "Переключите CSM Mode.")
                ),
                solutions = listOf("Поставьте ваш диск на 1-е место в списке загрузки BIOS (Boot Option #1).", "Проверьте SATA-кабель и кабель питания диска.", "Переключите режим UEFI / Legacy CSM.")
            ),

            // === КАТЕГОРИЯ 4: ЗВУК И МИКРОФОН ===
            Problem(
                id = "p4",
                title = "Пропал звук на компьютере в наушниках или колонках",
                categoryId = "c4",
                description = "Динамик в трее работает, но в наушниках абсолютная тишина.",
                causes = listOf("Штекер вставлен не в тот разъем", "Отключено устройство вывода", "Сбой службы Windows Audio"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Вставлен ли штекер колонок именно в ЗЕЛЕНЫЙ разъем audio-out?", "s2", "end_plug_audio", "s2", "Зеленый разъем отвечает за выходящий звук."),
                    DiagnosisStep("s2", "Выбрано ли правильное устройство вывода при клике на динамик в трее?", "end_audio_services", "end_select_device", "end_audio_services", "Выберите 'Динамики (Realtek Audio)'.")
                ),
                solutions = listOf("Вставьте 3.5мм штекер в зеленый разъем на задней панели.", "Выберите нужные динамики в трее.", "Перезапустите службу Windows Audio.")
            ),
            Problem(
                id = "p4_crackling",
                title = "Хрип, треск и фоновый шум в наушниках/колонках",
                categoryId = "c4",
                description = "При воспроизведении музыки или игр слышны щелчки, треск или посторонний гул.",
                causes = listOf("Наводки от блока питания/видеокарты на переднюю панель", "Плохой контакт 3.5мм разъема", "Завышена частота дискретизации"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Подключены ли наушники к передней панели корпуса ПК?", "end_plug_rear_panel", "s2", "s2", "Передняя панель корпуса часто собирает электрические наводки."),
                    DiagnosisStep("s2", "Пропадает ли хрип при снижении формата звука до 24 бит 48000 Гц?", "end_audio_format", "end_plug_rear_panel", "end_plug_rear_panel", "Параметры звука -> Свойства устройства -> Дополнительно.")
                ),
                solutions = listOf("Подключите наушники в разъем на ЗАДНЕЙ панели материнской платы.", "Измените формат звука на 24 бит, 48000 Гц (Студийное качество).", "Купите недорогую внешнюю USB-звуковую карту.")
            ),
            Problem(
                id = "p4_mic_quiet",
                title = "Не работает микрофон или тихо слышно в Discord/Skype",
                categoryId = "c4",
                description = "Собеседники вас не слышат, либо индикатор микрофона не реагирует на голос.",
                causes = listOf("Запрещен доступ к микрофону в конфиденциальности Windows", "Тихий уровень усиления", "Выбран встроенный веб-микрофон"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Разрешен ли доступ приложениям к микрофону в Параметрах Windows?", "s2", "end_mic_privacy", "s2", "Параметры -> Конфиденциальность -> Микрофон."),
                    DiagnosisStep("s2", "Установлен ли уровень микрофона на 80-100% в настройках звука?", "end_mic_gain", "end_mic_privacy", "end_mic_privacy", "Вкладка 'Запись' -> Свойства микрофона -> Уровни.")
                ),
                solutions = listOf("Включите тумблер 'Разрешить приложениям доступ к микрофону' в Windows.", "Поднимите уровень записи и Усиление микрофона (+10dB) в настройках.", "Выберите нужный микрофон по умолчанию.")
            ),
            Problem(
                id = "p4_hdmi_audio",
                title = "Звук идет через динамики монитора (HDMI), а не через колонки",
                categoryId = "c4",
                description = "После подключения ПК к телевизору или монитору по HDMI звук переключился на него.",
                causes = listOf("Автоматическое переключение аудиоустройства HDMI/DisplayPort"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Выбраны ли колонки Realtek по умолчанию в настройках звука?", "end_select_device", "end_select_device", "end_select_device", "Нажмите Win+R -> mmsys.cpl и нажмите 'По умолчанию'.")
                ),
                solutions = listOf("Нажмите на значок динамика возле часов и выберите ваши Колонки/Наушники.", "Отключите аудиоустройство монитора в Диспетчере устройств.")
            ),

            // === КАТЕГОРИЯ 5: ПЕРЕГРЕВ И ОХЛАЖДЕНИЕ ===
            Problem(
                id = "p5",
                title = "Компьютер сильно греется и шумит под нагрузкой",
                categoryId = "c5",
                description = "Вентиляторы постоянно гудят, температура процессора/видеокарты поднимается выше 80°C.",
                causes = listOf("Забился пылью радиатор", "Высохла термопаста", "Плохая продуваемость корпуса"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Шумит ли кулер и выключается ли ПК во время игр?", "s2", "end_clean_dust", "s2", "Самопроизвольное выключение — защита от перегрева."),
                    DiagnosisStep("s2", "Чистился ли ПК от пыли и менялась ли термопаста в течение года?", "end_cooler_hardware", "end_dust_paste", "end_dust_paste", "Со временем термопаста превращается в камень.")
                ),
                solutions = listOf("Продуйте радиатор и кулеры от пыли сжатым воздухом.", "Замените термопасту (например, MX-4 / DeepCool).", "Установите дополнительный вентилятор на выдув.")
            ),
            Problem(
                id = "p5_shutdown_games",
                title = "Самопроизвольное выключение ПК во время игр (защита от перегрева)",
                categoryId = "c5",
                description = "Запускаете требовательную игру, через 10-15 минут ПК резко гаснет без ошибок.",
                causes = listOf("Критический перегрев процессора (выше 90-100°C)", "Перегрев Блока Питания", "Срабатывание защиты OCP/OVP"),
                difficulty = "Высокая",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Проверяли ли вы температуры утилитами HWMonitor или AIDA64?", "s2", "end_check_temps", "s2", "Посмотрите температуру CPU и GPU в игре."),
                    DiagnosisStep("s2", "Превышает ли температура процессора 90°C?", "end_dust_paste", "end_check_psu_heat", "end_dust_paste", "Критическая температура процессора вызывает аварийное отключение.")
                ),
                solutions = listOf("Срочно замените термопасту и очистите радиатор.", "Убедитесь, что кулер плотно прижат к процессору.", "Проверьте блок питания на перегрев.")
            ),
            Problem(
                id = "p5_fan_100",
                title = "Вентиляторы шумят на 100% оборотов даже в простое",
                categoryId = "c5",
                description = "Только включили ПК, ни одной программы не запущены, а кулеры орут как турбина.",
                causes = listOf("Кулер подключен к 3-pin вместо 4-pin PWM", "Сбился профиль вращения в BIOS", "Вирус-майнер греет процессор"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Грузит ли какой-то процесс ЦП на 50-100% в Диспетчере задач?", "end_virus_miner", "s2", "s2", "Проверьте вкладку 'Процессы'."),
                    DiagnosisStep("s2", "Настроен ли профиль работы вентиляторов (Smart Fan / PWM) в BIOS?", "end_bios_fan_curve", "end_bios_fan_curve", "end_bios_fan_curve", "В BIOS включите режим PWM Control.")
                ),
                solutions = listOf("Настройте кривую оборотов вентилятора (Fan Curve) в BIOS.", "Проверьте систему на фоновые вирусы.", "Подключите кулер к разъему CPU_FAN на материнской плате.")
            ),
            Problem(
                id = "p5_laptop_hot",
                title = "Ноутбук сильно нагревается и обжигает руки",
                categoryId = "c5",
                description = "Корпус ноутбука горячий, клавиатура нагревается, система сбрасывает частоты (Троттлинг).",
                causes = listOf("Забита пылью решетка радиатора (пылевой валенок)", "Высохли термопрокладки/термопаста", "Ноутбук стоит на мягкой поверхности"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep("s1", "Стоит ли ноутбук на кровати/пледе во время работы?", "end_hard_surface", "s2", "s2", "Мягкие поверхности полностью перекрывают забор воздуха снизу."),
                    DiagnosisStep("s2", "Чистился ли ноутбук с разбором более 1 года назад?", "end_clean_laptop_dust", "end_clean_laptop_dust", "end_clean_laptop_dust", "В ноутбуках пыль спрессовывается в плотную пробку.")
                ),
                solutions = listOf("Используйте ноутбук только на твердой ровной поверхности или подставке.", "Проведите чистку СО с заменой термопасты.", "Купите охлаждающую подставку.")
            )
        )
    }
}
